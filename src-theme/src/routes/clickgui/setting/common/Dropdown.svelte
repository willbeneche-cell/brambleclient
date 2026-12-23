<script lang="ts" context="module">
    let created = 0;
</script>

<script lang="ts">
    import {createEventDispatcher, tick} from "svelte";
    import {cubicOut} from "svelte/easing";
    import {convertToSpacedString, spaceSeperatedNames} from "../../../../theme/theme_config";
    import {escapeLayer} from "../../../../integration/escape";
    import {portal} from "../../../../integration/util";
    import {motion} from "../../../../util/motion";

    export let name: string;
    export let options: string[];
    export let value: string;

    const MAX_OPTIONS_HEIGHT = 240;
    const dropdownDuration = motion(140);

    const dispatch = createEventDispatcher();
    const id = `dropdown-${created++}`;

    let expanded = false;
    let activeIndex = 0;
    let dropdownHead: HTMLElement;
    let optionsElement: HTMLElement | undefined;
    let optionsStyle = "";

    /** Unfolds from the head. `scale` adds to the transform, which follows the scale of the ClickGUI. */
    function unfold(_: Element) {
        return {
            duration: dropdownDuration,
            easing: cubicOut,
            css: (t: number) => `opacity: ${t}; scale: 1 ${0.94 + 0.06 * t}`
        };
    }

    function windowClickHide(e: MouseEvent) {
        if (!dropdownHead.contains(e.target as Node)) {
            expanded = false;
        }
    }

    function updateValue(v: string) {
        value = v;
        expanded = false;
        dispatch("change");
    }

    async function toggleExpanded() {
        expanded = !expanded;
        if (!expanded) {
            return;
        }

        activeIndex = Math.max(0, options.indexOf(value));
        await tick();
        updateOptionsPosition();
        await tick();
        showActiveOption();
    }

    function showActiveOption() {
        optionsElement?.children[activeIndex]?.scrollIntoView({block: "nearest"});
    }

    // Select-only combobox, https://www.w3.org/WAI/ARIA/apg/patterns/combobox/examples/combobox-select-only/
    async function handleKeyDown(e: KeyboardEvent) {
        if (!expanded) {
            if (["ArrowDown", "ArrowUp", "Enter", " "].includes(e.key)) {
                e.preventDefault();
                await toggleExpanded();
            }
            return;
        }

        switch (e.key) {
            case "ArrowDown":
                activeIndex = Math.min(activeIndex + 1, options.length - 1);
                break;
            case "ArrowUp":
                activeIndex = Math.max(activeIndex - 1, 0);
                break;
            case "Home":
                activeIndex = 0;
                break;
            case "End":
                activeIndex = options.length - 1;
                break;
            case "Enter":
            case " ":
                updateValue(options[activeIndex]);
                break;
            case "Tab":
                closeDropdown();
                return;
            default:
                return;
        }

        e.preventDefault();
        await tick();
        showActiveOption();
    }

    function updateOptionsPosition() {
        if (!expanded || !optionsElement) {
            return;
        }

        const bounds = dropdownHead.getBoundingClientRect();
        const scale = bounds.width / dropdownHead.offsetWidth;
        const spaceBelow = (window.innerHeight - bounds.bottom) / scale - 8;
        const spaceAbove = bounds.top / scale - 8;
        const opensAbove = spaceBelow < Math.min(optionsElement.scrollHeight, MAX_OPTIONS_HEIGHT)
            && spaceAbove > spaceBelow;

        optionsStyle = [
            `left: ${bounds.left}px`,
            opensAbove ? `bottom: ${window.innerHeight - bounds.top + 4 * scale}px` : `top: ${bounds.bottom + 4 * scale}px`,
            `width: ${dropdownHead.offsetWidth}px`,
            `max-height: ${Math.min(MAX_OPTIONS_HEIGHT, opensAbove ? spaceAbove : spaceBelow)}px`,
            `transform-origin: ${opensAbove ? "bottom" : "top"} left`,
            `--dropdown-scale: ${scale}`
        ].join(";");
    }

    function closeDropdown() {
        expanded = false;
    }

    function handleScroll(e: Event) {
        if (e.target !== optionsElement) {
            closeDropdown();
        }
    }

    const layer = escapeLayer(closeDropdown);
    $: layer.setOpen(expanded);
</script>

<svelte:window
        on:click={windowClickHide}
        on:resize={updateOptionsPosition}
        on:scroll|capture={handleScroll}
/>

<div class="dropdown">
    <span class="name" id="{id}-name">{name}</span>

    <!-- svelte-ignore a11y-click-events-have-key-events -->
    <div
            class="head"
            role="combobox"
            tabindex="0"
            aria-labelledby="{id}-name"
            aria-haspopup="listbox"
            aria-controls="{id}-options"
            aria-expanded={expanded}
            aria-activedescendant={expanded ? `${id}-option-${activeIndex}` : undefined}
            bind:this={dropdownHead}
            on:click={toggleExpanded}
            on:keydown={handleKeyDown}
    >
        <span class="text">{$spaceSeperatedNames ? convertToSpacedString(value) : value}</span>
        <span class="icon"></span>
    </div>

    {#if expanded}
        <div
                class="options"
                id="{id}-options"
                role="listbox"
                aria-labelledby="{id}-name"
                style={optionsStyle}
                bind:this={optionsElement}
                use:portal
                transition:unfold|global
        >
            {#each options as o, index (o)}
                <!-- svelte-ignore a11y-click-events-have-key-events, a11y_interactive_supports_focus -->
                <div
                        class="option"
                        class:active={index === activeIndex}
                        id="{id}-option-{index}"
                        role="option"
                        aria-selected={o === value}
                        on:mouseenter={() => activeIndex = index}
                        on:click={() => updateValue(o)}
                >
                    {$spaceSeperatedNames ? convertToSpacedString(o) : o}
                </div>
            {/each}
        </div>
    {/if}
</div>

<style lang="scss">
  @use "../../setting-layout" as *;

  .dropdown {
    @include labelled-control;
    padding: 0;
  }

  .name {
    @include label;
  }

  .head {
    @include button;
    display: flex;
    align-items: center;
    justify-content: space-between;
    column-gap: 10px;
    min-width: 0;

    /* It opens instead of giving in */
    &:active {
      transform: none;
    }

    &:focus-visible,
    &[aria-expanded="true"] {
      border-color: var(--clickgui-input-focus-border-color);
      box-shadow: 0 0 0 3px var(--accent-glow-color);
    }

    .text {
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .icon {
      @include masked-icon("clickgui/icon-settings-expand", 11px);
      transition: transform 150ms var(--ease-out);
    }

    &[aria-expanded="true"] .icon {
      transform: scaleY(-1);
    }
  }

  .options {
    --dropdown-scale: 1;

    position: fixed;
    z-index: 999999;
    padding: 5px;
    border: solid 1px var(--glass-border-color);
    border-radius: 9px;
    overflow: hidden auto;
    background-color: var(--glass-popup-color);
    box-shadow: var(--glass-popup-shadow);
    backdrop-filter: var(--glass-filter);
    transform: scale(var(--dropdown-scale));

    &::-webkit-scrollbar {
      width: 6px;
    }
  }

  .option {
    position: relative;
    min-height: 32px;
    padding: 7px 10px 7px 32px;
    border-radius: 6px;
    color: var(--clickgui-text-color);
    font-size: 13px;
    font-weight: 500;
    overflow-wrap: anywhere;
    cursor: pointer;

    &.active {
      background-color: var(--clickgui-dropdown-option-active-background-color);
    }

    &[aria-selected="true"] {
      color: var(--accent-text-color);
      font-weight: 600;

      &::before {
        @include masked-icon("menu/icon-tick", 12px);
        content: "";
        position: absolute;
        top: 10px;
        left: 11px;
      }
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .head .icon {
      transition: none;
    }
  }
</style>
