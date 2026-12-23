<script lang="ts">
    import {createEventDispatcher} from "svelte";
    import {itemTextureUrl} from "../../../../integration/rest";
    import SwitchTrack from "../common/SwitchTrack.svelte";

    const dispatch = createEventDispatcher<{
        toggle: { value: string, enabled: boolean }
    }>();

    export let value: string;
    export let name: string;
    export let icon: string | undefined;
    export let enabled: boolean;
    // NOTE: It would be better if enabled state handling was performed by a wrapper element.
    export let showEnabledState = true;
    export let pointerCursor = true;

    let showingFallbackImage = false;

    function showFallbackIcon(event: Event) {
        const img = event.currentTarget as HTMLImageElement;

        showingFallbackImage = true;
        img.src = itemTextureUrl("minecraft:grass_block");
    }
</script>

<!-- Without the pointer cursor it only shows an item, and there is nothing to press -->
<svelte:element
        this={pointerCursor ? "button" : "div"}
        type={pointerCursor ? "button" : undefined}
        role={pointerCursor ? undefined : "group"}
        aria-pressed={showEnabledState ? enabled : undefined}
        class="item"
        class:pointer-cursor={pointerCursor}
        on:click={() => dispatch("toggle", {enabled: !enabled, value: value})}
>
    {#if icon}
        <img class="icon" class:fallback={showingFallbackImage} src="{icon}" alt="" on:error={showFallbackIcon}/>
    {/if}
    <span class="name">{name}</span>
    {#if showEnabledState}
        <SwitchTrack checked={enabled}/>
    {/if}
</svelte:element>

<style lang="scss">
  .item {
    display: flex;
    align-items: center;
    column-gap: 8px;
    width: 100%;
    min-height: 36px;
    padding: 2px 8px;
    border: none;
    border-radius: 7px;
    background-color: transparent;
    font-family: "Inter", sans-serif;
    text-align: left;

    &.pointer-cursor {
      cursor: pointer;

      &:hover {
        background-color: var(--surface-hover-color);
      }
    }
  }

  .icon {
    width: 25px;
    height: 25px;

    &.fallback {
      filter: grayscale(1);
    }
  }

  .name {
    flex: 1;
    overflow: hidden;
    color: var(--clickgui-text-color);
    font-size: 13px;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
</style>
