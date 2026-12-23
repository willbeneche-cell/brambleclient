<script lang="ts">
    import ClickGui from "./ClickGui.svelte";
    import ClickGuiWindow from "./ClickGuiWindow.svelte";
    import GlobalSettings from "./GlobalSettings.svelte";
    import ScaledClickGuiContent from "./ScaledClickGuiContent.svelte";
    import Tabs from "./tabs/Tabs.svelte";
    import {gridSize, os, scaleFactor, snappingEnabled} from "./clickgui_store";
    import type {ConfigurableSetting, TogglableSetting} from "../../integration/types";
    import {onMount} from "svelte";
    import {fly} from "svelte/transition";
    import {
        getClientInfo,
        getGameWindow,
        getModuleSettings,
        setHudEditorSelected,
        setTyping
    } from "../../integration/rest";
    import {listen} from "../../integration/ws";
    import type {ClickGuiValueChangeEvent, ScaleFactorChangeEvent} from "../../integration/events";
    import HudEditor from "./tabs/hud_editor/HudEditor.svelte";
    import ComponentDrawer from "./tabs/hud_editor/drawer/ComponentDrawer.svelte";
    import {isTextEntry} from "../../util/utils";
    import {persistentDataLoaded, setItem} from "../../integration/persistent_storage";
    import {motion} from "../../util/motion";

    const TAB_KEY = "clickgui.tab";
    const motionDuration = motion(160);

    // The title is stored as the active tab, so only the label is free to change
    const tabs = [
        {title: "ClickGUI", label: "Modules"},
        {title: "HUD Editor", label: "HUD editor"},
        {title: "Settings", label: "Settings"},
    ];

    let activeTab = $state(0);
    const activeTitle = $derived(tabs[activeTab].title);
    const editingHud = $derived(activeTitle === "HUD Editor");
    let tabRestored = false;
    let minecraftScaleFactor = $state(2);
    let clickGuiScaleFactor = $state(1);

    $effect(() => {
        $scaleFactor = minecraftScaleFactor * clickGuiScaleFactor;
    });

    $effect(() => {
        const title = activeTitle;
        if (tabRestored) {
            setItem(TAB_KEY, title);
        }
    });

    async function restoreTab() {
        await persistentDataLoaded;
        const stored = tabs.findIndex(tab => tab.title === localStorage.getItem(TAB_KEY));
        if (stored >= 0) {
            activeTab = stored;
        }
        tabRestored = true;
    }

    /**
     * The client has to know whether the user is typing, otherwise key presses
     * that are meant for a text field are also handled as game input - see
     * `ModuleClickGui.isInSearchBar`.
     *
     * Focus events bubble, so tracking them here covers every text field of the
     * ClickGUI, including the ones rendered by the HUD editor.
     */
    async function handleFocusIn(event: FocusEvent) {
        await setTyping(isTextEntry(event.target));
    }

    async function handleFocusOut(event: FocusEvent) {
        // `relatedTarget` is the element that receives the focus, so moving
        // from one text field to another does not report a pause in typing.
        await setTyping(isTextEntry(event.relatedTarget));
    }

    /**
     * A control that was clicked would keep the focus, and then take the keys that are
     * meant for the search bar or the game. Elements that go on to use the keyboard opt out.
     */
    function releasePointerFocus(event: MouseEvent) {
        const focused = document.activeElement;
        // Clicks caused by the keyboard have no detail
        if (event.detail > 0 && focused instanceof HTMLElement
            && focused.matches("button:not([data-keep-focus]), input[type=checkbox]")) {
            focused.blur();
        }
    }

    function applyValues(configurable: ConfigurableSetting) {
        const scaleValue = configurable.value.find(v => v.name === "Scale");
        const snappingValue = configurable.value.find(v => v.name === "Snapping") as TogglableSetting | undefined;

        if (scaleValue) {
            clickGuiScaleFactor = scaleValue.value as number;
        }

        if (snappingValue) {
            $snappingEnabled = snappingValue.value.find(v => v.name === "Enabled")?.value as boolean ?? true;
            $gridSize = snappingValue.value.find(v => v.name === "GridSize")?.value as number ?? 10;
        }
    }

    onMount(async () => {
        await setHudEditorSelected(false);
        restoreTab();

        $os = (await getClientInfo()).os;

        const gameWindow = await getGameWindow();
        minecraftScaleFactor = gameWindow.scaleFactor;

        const clickGuiSettings = await getModuleSettings("ClickGUI");
        applyValues(clickGuiSettings);

        await setTyping(false);
    });

    listen("scaleFactorChange", (e: ScaleFactorChangeEvent) => {
        minecraftScaleFactor = e.scaleFactor;
    });

    listen("clickGuiValueChange", (e: ClickGuiValueChangeEvent) => {
        applyValues(e.configurable);
    });
</script>

<svelte:window onfocusin={handleFocusIn} onfocusout={handleFocusOut}/>

<!-- svelte-ignore a11y_click_events_have_key_events, a11y_no_static_element_interactions -->
<div
        class="tabbed-clickgui"
        class:darken={!editingHud}
        onclick={releasePointerFocus}
>
    {#if editingHud}
        <HudEditor/>
    {/if}

    <ScaledClickGuiContent>
        <ClickGuiWindow docked={editingHud}>
            {#snippet header()}
                <Tabs {tabs} bind:activeTab/>
                {#if editingHud}
                    <ComponentDrawer/>
                {/if}
            {/snippet}

            {#if activeTitle === "ClickGUI"}
                <div class="tab-content" in:fly={{duration: motionDuration, x: -10}}>
                    <ClickGui/>
                </div>
            {:else if activeTitle === "Settings"}
                <div class="tab-content" in:fly={{duration: motionDuration, x: 10}}>
                    <GlobalSettings/>
                </div>
            {/if}
        </ClickGuiWindow>
    </ScaledClickGuiContent>
</div>

<style lang="scss">
  .tabbed-clickgui {
    overflow: hidden;
    position: absolute;
    inset: 0;
    transition: background-color 160ms ease;

    &.darken {
      background-color: var(--clickgui-overlay-background-color);
    }
  }

  .tab-content {
    height: 100%;
  }
</style>
