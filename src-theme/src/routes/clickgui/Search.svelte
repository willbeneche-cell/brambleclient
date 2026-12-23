<script lang="ts">
    import type {ConfigurableSetting, Module} from "../../integration/types";
    import {getModuleSettings, setModuleEnabled} from "../../integration/rest";
    import {listen} from "../../integration/ws";
    import type {ClickGuiValueChangeEvent, KeyboardKeyEvent, ModuleActivationEvent} from "../../integration/events";
    import {onMount} from "svelte";
    import {isClickGuiScreen} from "../../util/utils";
    import {escapeLayer} from "../../integration/escape";

    let {results, query = $bindable(), selectedIndex = $bindable(), onlocate}: {
        results: Module[];
        query: string;
        selectedIndex: number;
        onlocate: (module: Module) => void;
    } = $props();

    let autoFocus = true;
    let inputElement: HTMLInputElement;

    function reset() {
        query = "";
        selectedIndex = 0;
    }

    const layer = escapeLayer(reset);
    $effect(() => layer.setOpen(!!query));

    /**
     * Any other focused control handles the keys itself.
     */
    function hasKeyboard() {
        return document.activeElement === inputElement || document.activeElement === document.body;
    }

    async function handleKeyDown(e: KeyboardKeyEvent) {
        if (!isClickGuiScreen(e.screen) || !hasKeyboard()) {
            return;
        }

        if (results.length === 0 || e.action === 0) {
            return;
        }

        const selected = results[selectedIndex];

        switch (e.key) {
            case "key.keyboard.down":
                selectedIndex = (selectedIndex + 1) % results.length;
                break;
            case "key.keyboard.up":
                selectedIndex = (selectedIndex - 1 + results.length) % results.length;
                break;
            case "key.keyboard.enter":
                await setModuleEnabled(selected.name, !selected.enabled);
                break;
            case "key.keyboard.tab":
                onlocate(selected);
                break;
        }
    }

    function handleWindowKeyDown(e: KeyboardEvent) {
        if (!hasKeyboard()) {
            return;
        }

        // These move through the results, and only without any through the page
        if (results.length > 0 && !e.shiftKey && ["ArrowDown", "ArrowUp", "Tab"].includes(e.key)) {
            e.preventDefault();
        }

        if (autoFocus && e.key !== "Tab") {
            inputElement.focus();
        }
    }

    function applyValues(configurable: ConfigurableSetting) {
        autoFocus = configurable.value.find(v => v.name === "SearchBarAutoFocus")?.value as boolean ?? true;
    }

    onMount(async () => {
        const clickGuiSettings = await getModuleSettings("ClickGUI");
        applyValues(clickGuiSettings);

        if (autoFocus) {
            inputElement.focus();
        }
    });

    listen("keyboardKey", handleKeyDown);

    listen("clickGuiValueChange", (e: ClickGuiValueChangeEvent) => {
        applyValues(e.configurable);
    });

    // The page stays loaded while the in-game ClickGUI is closed
    listen("moduleActivation", (e: ModuleActivationEvent) => {
        if (e.moduleName === "ClickGUI") {
            reset();
        }
    });
</script>

<svelte:window onkeydown={handleWindowKeyDown}/>

<div class="search">
    <img class="icon" src="img/menu/icon-search.svg" alt="">
    <input
            type="text"
            class="search-input"
            placeholder="Search all modules"
            aria-label="Search all modules"
            spellcheck="false"
            bind:value={query}
            bind:this={inputElement}
            oninput={() => selectedIndex = 0}
    />

    {#if query}
        {#if results.length > 0}
            <span class="hints">
                <span><kbd>Up</kbd> <kbd>Down</kbd> select</span>
                <span><kbd>Enter</kbd> toggle</span>
                <span><kbd>Tab</kbd> locate</span>
            </span>
        {/if}
        <button type="button" class="clear" aria-label="Clear search" onclick={reset}>
            <img src="img/clickgui/icon-cross.svg" alt="">
        </button>
    {/if}
</div>

<style lang="scss">
  .search {
    flex: 0 0 auto;
    display: flex;
    align-items: center;
    column-gap: 11px;
    height: 42px;
    margin: 0 14px;
    padding: 0 7px 0 14px;
    border: solid 1px var(--clickgui-input-border-color);
    border-radius: 8px;
    background-color: var(--clickgui-input-background-color);
    transition: border-color 120ms ease, box-shadow 120ms ease;

    &:focus-within {
      border-color: var(--clickgui-input-focus-border-color);
      box-shadow: 0 0 0 3px var(--accent-glow-color);
    }
  }

  .icon {
    width: 16px;
    height: 16px;
  }

  .search-input {
    flex: 1;
    min-width: 0;
    height: 100%;
    border: none;
    background-color: transparent;
    color: var(--clickgui-text-color);
    font-family: "Inter", sans-serif;
    font-size: 14px;

    &::placeholder {
      color: var(--clickgui-text-dimmed-color);
    }
  }

  .hints {
    display: none;
    column-gap: 14px;
    color: var(--clickgui-text-dimmed-color);
    font-size: 12px;
    white-space: nowrap;

    kbd {
      padding: 2px 5px;
      border: solid 1px var(--control-border-color);
      border-bottom-width: 2px;
      border-radius: 4px;
      color: var(--clickgui-text-color);
      font-family: inherit;
      font-size: 11px;
    }

    @container clickgui-window (min-width: 641px) {
      display: flex;
    }
  }

  .clear {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 28px;
    height: 28px;
    border: none;
    border-radius: 6px;
    background-color: transparent;
    cursor: pointer;
    transition: background-color 120ms ease;

    &:hover {
      background-color: var(--surface-hover-color);
    }
  }
</style>
