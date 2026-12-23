<script lang="ts">
    import {onMount, type Snippet} from "svelte";
    import {fly} from "svelte/transition";
    import BrandLogo from "../../components/BrandLogo.svelte";
    import type {KeyboardKeyEvent} from "../../integration/events";
    import {persistentDataLoaded, setItem} from "../../integration/persistent_storage";
    import {listen} from "../../integration/ws";
    import {gridSize, scaleFactor, snappingEnabled} from "./clickgui_store";
    import {motion} from "../../util/motion";

    interface Point {
        x: number;
        y: number;
    }

    const OFFSET_KEY = "clickgui.window";
    const entryDuration = motion(180);

    let {docked, header, children}: {
        /** Reduces the window to its header, at the top of the screen */
        docked: boolean;
        header: Snippet;
        children: Snippet;
    } = $props();

    // Relative to the center, so that the window stays centered at every resolution until it is moved
    let offset = $state<Point>({x: 0, y: 0});
    // Where the pointer holds the window, relative to its top left corner
    let grabbedAt = $state<Point | null>(null);
    let ignoreGrid = false;

    let screenWidth = $state(0);
    let screenHeight = $state(0);
    let width = $state(0);
    let height = $state(0);

    const pixelRatio = $derived(2 / $scaleFactor);
    const maxLeft = $derived(Math.max(0, screenWidth * pixelRatio - width));
    const maxTop = $derived(Math.max(0, screenHeight * pixelRatio - height));
    const left = $derived(clamp(maxLeft / 2 + offset.x, 0, maxLeft));
    const top = $derived(clamp(maxTop / 2 + offset.y, 0, maxTop));

    function clamp(number: number, min: number, max: number) {
        return Math.max(min, Math.min(number, max));
    }

    function snapToGrid(value: number): number {
        if (ignoreGrid || !$snappingEnabled) return value;

        return Math.round(value / $gridSize) * $gridSize;
    }

    function handleMouseDown(e: MouseEvent) {
        if (docked || e.button > 1 || (e.target as Element).closest("button, input")) return;

        grabbedAt = {
            x: e.clientX * pixelRatio - left,
            y: e.clientY * pixelRatio - top
        };
    }

    function handleMouseMove(e: MouseEvent) {
        if (!grabbedAt) return;

        offset = {
            x: clamp(snapToGrid(e.clientX * pixelRatio - grabbedAt.x), 0, maxLeft) - maxLeft / 2,
            y: clamp(snapToGrid(e.clientY * pixelRatio - grabbedAt.y), 0, maxTop) - maxTop / 2
        };
    }

    function handleMouseUp() {
        if (!grabbedAt) return;

        grabbedAt = null;
        setItem(OFFSET_KEY, JSON.stringify(offset));
    }

    onMount(async () => {
        await persistentDataLoaded;
        const stored = localStorage.getItem(OFFSET_KEY);
        if (stored) {
            offset = JSON.parse(stored);
        }
    });

    listen("keyboardKey", (e: KeyboardKeyEvent) => {
        if (e.key === "key.keyboard.left.shift") {
            ignoreGrid = e.action === 1;
        }
    });
</script>

<svelte:window
        bind:innerWidth={screenWidth}
        bind:innerHeight={screenHeight}
        onmousemove={handleMouseMove}
        onmouseup={handleMouseUp}
/>

{#if grabbedAt && $snappingEnabled}
    <div class="grid" style="background-size: {$gridSize}px {$gridSize}px;"></div>
{/if}

<div
        class="window glass"
        class:docked
        style:left={docked ? null : `${left}px`}
        style:top={docked ? null : `${top}px`}
        bind:offsetWidth={width}
        bind:offsetHeight={height}
        transition:fly|global={{duration: entryDuration, y: 8}}
>
    <!-- svelte-ignore a11y_no_static_element_interactions -->
    <div class="header" class:grabbed={grabbedAt} onmousedown={handleMouseDown}>
        {#if !docked}
            <BrandLogo size={20}/>
        {/if}
        {@render header()}
    </div>

    {#if !docked}
        <div class="body">
            {@render children()}
        </div>
    {/if}
</div>

<style lang="scss">
  .grid {
    position: absolute;
    inset: 0;
    background-image: linear-gradient(to right, var(--clickgui-grid-color) 1px, transparent 1px),
    linear-gradient(to bottom, var(--clickgui-grid-color) 1px, transparent 1px);
  }

  .window {
    position: absolute;
    display: flex;
    flex-direction: column;
    pointer-events: auto;

    &:not(.docked) {
      width: min(940px, 100% - 32px);
      height: min(620px, 100% - 32px);
      overflow: clip;
      container: clickgui-window / inline-size;
    }

    &.docked {
      top: 12px;
      left: 50%;
      transform: translateX(-50%);
    }
  }

  .header {
    flex: 0 0 auto;
    position: relative;
    display: flex;
    align-items: center;
    justify-content: space-between;
    column-gap: 16px;
    height: 56px;
    padding: 0 12px 0 20px;

    .window:not(.docked) & {
      border-bottom: solid 1px var(--clickgui-divider-color);
      cursor: grab;
    }

    .window:not(.docked) &.grabbed {
      cursor: grabbing;
    }

    .docked & {
      height: 52px;
      padding: 0 8px;
    }

    /* The tabs need all of the width */
    @container clickgui-window (max-width: 400px) {
      justify-content: center;
      padding: 0 4px;

      :global(.brand-logo) {
        display: none;
      }
    }
  }

  .body {
    flex: 1;
    min-height: 0;
  }
</style>
