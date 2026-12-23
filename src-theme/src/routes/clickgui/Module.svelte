<script lang="ts">
    import {onMount} from "svelte";
    import {
        getModuleSettings,
        setModuleSettings,
        setModuleEnabled,
    } from "../../integration/rest";
    import type {ConfigurableSetting} from "../../integration/types";
    import ExpandArrow from "./setting/common/ExpandArrow.svelte";
    import GenericSetting from "./setting/common/GenericSetting.svelte";
    import SwitchTrack from "./setting/common/SwitchTrack.svelte";
    import {slide} from "svelte/transition";
    import {highlightModuleName} from "./clickgui_store";
    import {setItem} from "../../integration/persistent_storage";
    import {convertToSpacedString, spaceSeperatedNames} from "../../theme/theme_config";
    import {motion} from "../../util/motion";

    const motionDuration = motion(150);

    export let name: string;
    export let enabled: boolean;
    export let description: string;
    export let aliases: string[];
    /** Only set for search results, which lead back to the category they are from */
    export let category: string | undefined = undefined;
    export let selected = false;
    export let onlocate: () => void;

    let rowElement: HTMLElement;
    let configurable: ConfigurableSetting | undefined;
    const path = `clickgui.${name}`;
    const descriptionId = `module-description-${name}`;
    let expanded = localStorage.getItem(path) === "true";

    $: displayName = $spaceSeperatedNames ? convertToSpacedString(name) : name;
    $: displayAliases = $spaceSeperatedNames ? aliases.map(convertToSpacedString) : aliases;
    $: highlighted = name === $highlightModuleName;

    $: if (selected) {
        rowElement?.scrollIntoView({block: "nearest"});
    }

    $: if (highlighted) {
        setTimeout(() => {
            rowElement?.scrollIntoView({
                behavior: "smooth",
                block: "center",
            });
        }, 150);
    }

    onMount(() => {
        if (expanded) {
            fetchModuleSettings();
        }
    });

    async function fetchModuleSettings() {
        configurable = await getModuleSettings(name);
    }

    async function updateModuleSettings() {
        await setModuleSettings(name, configurable!);
        await fetchModuleSettings();
    }

    async function toggleModule() {
        await setModuleEnabled(name, !enabled);
    }

    function toggleExpanded() {
        expanded = !expanded;
        handleExpandedChange();
    }

    function handleExpandedChange() {
        setItem(path, expanded.toString());

        if (expanded) {
            // The setting editors only read their value once, so they have to wait for the current one
            configurable = undefined;
            fetchModuleSettings();
        }
    }
</script>

<div class="module" class:selected class:highlighted class:enabled>
    <!-- svelte-ignore a11y-no-static-element-interactions -->
    <div
            class="row"
            bind:this={rowElement}
            on:contextmenu|preventDefault={category ? onlocate : toggleExpanded}
    >
        <button
                type="button"
                class="toggle"
                role="switch"
                aria-checked={enabled}
                aria-label={displayName}
                aria-describedby={descriptionId}
                on:click={toggleModule}
        >
            <SwitchTrack checked={enabled}/>
            <span class="text">
                <span class="name">{displayName}</span>
                {#if displayAliases.length > 0}
                    <span class="aliases">aka {displayAliases.join(", ")}</span>
                {/if}
                <span class="description" class:expanded id={descriptionId}>{description}</span>
            </span>
        </button>

        {#if category}
            <button type="button" class="category" title="Show in {category}" on:click={onlocate}>{category}</button>
        {/if}

        <ExpandArrow bind:expanded label="{displayName} settings" on:click={handleExpandedChange}/>
    </div>

    <!-- Not global: Svelte 5.57 keeps rows without transitions if they leave the list along with one that has them -->
    {#if expanded && configurable}
        <div class="settings" in:slide={{ duration: motionDuration }} out:slide={{ duration: motionDuration }}>
            {#each configurable.value as setting (setting.name)}
                <GenericSetting {path} bind:setting on:change={updateModuleSettings}/>
            {/each}
        </div>
    {/if}
</div>

<style lang="scss">
  .module {
    position: relative;

    &:not(:last-child) {
      border-bottom: solid 1px var(--clickgui-divider-color);
    }

    /* Marks an enabled module, along with its switch */
    &::before {
      content: "";
      position: absolute;
      z-index: 1;
      top: 0;
      bottom: 0;
      left: 0;
      width: 3px;
      background-color: var(--clickgui-module-highlight-color);
      opacity: 0;
      transform: scaleY(0.3);
      transition: opacity 120ms ease, transform 180ms var(--ease-out);
      pointer-events: none;
    }

    &.enabled::before {
      opacity: 1;
      transform: none;
    }
  }

  .row {
    display: flex;
    align-items: center;
    min-height: 64px;
    padding-right: 10px;
    transition: background-color 120ms ease;

    .enabled & {
      background-color: var(--clickgui-module-enabled-background-color);
    }

    &:hover {
      background-color: var(--clickgui-module-hover-background-color);
    }

    .selected & {
      background-color: var(--clickgui-module-selected-background-color);
    }

    .highlighted & {
      box-shadow: inset 0 0 0 2px var(--clickgui-module-highlight-color);
    }
  }

  .toggle {
    flex: 1;
    display: flex;
    align-items: center;
    column-gap: 16px;
    min-width: 0;
    min-height: 64px;
    padding: 11px 12px 11px 18px;
    border: none;
    background-color: transparent;
    font-family: "Inter", sans-serif;
    text-align: left;
    cursor: pointer;

    &:focus-visible {
      outline-offset: -4px;
    }
  }

  .text {
    min-width: 0;
    line-height: 1.4;
  }

  .name {
    color: var(--clickgui-text-color);
    font-size: 15px;
    font-weight: 600;
    letter-spacing: -0.01em;
  }

  .aliases {
    margin-left: 6px;
    color: var(--clickgui-text-dimmed-color);
    font-size: 12px;
  }

  .description {
    display: -webkit-box;
    overflow: hidden;
    color: var(--clickgui-text-dimmed-color);
    font-size: 13px;
    -webkit-box-orient: vertical;
    line-clamp: 2;
    -webkit-line-clamp: 2;

    &.expanded {
      line-clamp: unset;
      -webkit-line-clamp: unset;
    }
  }

  .category {
    flex: 0 0 auto;
    margin-right: 6px;
    padding: 6px 9px;
    border: none;
    border-radius: 6px;
    background-color: transparent;
    color: var(--clickgui-text-dimmed-color);
    font-family: "Inter", sans-serif;
    font-size: 12px;
    font-weight: 500;
    cursor: pointer;
    transition: background-color 120ms ease;

    &:hover {
      background-color: var(--clickgui-button-background-color);
      color: var(--clickgui-text-color);
    }

    @container clickgui-window (max-width: 400px) {
      display: none;
    }
  }

  /* Lines up with the name of the module */
  .settings {
    container-type: inline-size;
    padding: 8px 18px 14px 72px;
    border-top: solid 1px var(--clickgui-divider-color);
    background-color: var(--clickgui-module-settings-background-color);

    @container clickgui-window (max-width: 640px) {
      padding: 8px 14px 12px 18px;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .module::before {
      transition: none;
    }
  }
</style>
