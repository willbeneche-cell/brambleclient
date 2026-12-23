<script lang="ts">
    import {createEventDispatcher} from "svelte";
    import RippleLoader from "../RippleLoader.svelte";

    export let image: string;
    export let imageText: string | null = null;
    export let imageTextBackgroundColor: string | null = null;
    export let title: string;
    export let favorite = false;

    const dispatch = createEventDispatcher();

    let previewImageLoaded = false;
</script>

<!-- svelte-ignore a11y-click-events-have-key-events -->
<!-- svelte-ignore a11y-no-static-element-interactions -->
<div class="menu-list-item" on:dblclick={() => dispatch("dblclick")}>
    <div class="image">
        {#if !previewImageLoaded}
            <div class="loader">
                <RippleLoader />
            </div>
        {/if}
        <img class="preview" on:load={() => previewImageLoaded = true} src={image} alt="">
        <span class="text" class:visible={imageText !== null && imageTextBackgroundColor !== null}
              style="background-color: {imageTextBackgroundColor};">{imageText}</span>
        {#if favorite}
            <img class="favorite-mark" src="img/menu/icon-favorite-mark.svg" alt="Favorite">
        {/if}
    </div>
    <div class="title">
        <span class="text">{title}</span>
        <slot name="tag"/>
    </div>
    <div class="subtitle">
        <slot name="subtitle"/>
    </div>
    <div class="buttons">
        <div class="active">
            <slot name="active-visible"/>
        </div>

        <slot name="always-visible"/>
    </div>
</div>

<style lang="scss">

  .menu-list-item {
    display: grid;
    grid-template-areas:
        "a b c"
        "a d c";
    grid-template-columns: max-content minmax(0, 1fr) max-content;
    padding: 13px 18px;
    column-gap: 18px;
    row-gap: 4px;
    border-radius: 8px;
    transition: background-color 120ms ease;
    align-items: center;
    cursor: grab;

    &:hover {
      background-color: var(--menu-list-item-hover-background-color);

      .subtitle {
        color: var(--menu-list-item-hover-subtitle-color);
      }

    }

    /* Also for the keyboard, which can reach the hidden buttons */
    &:hover .buttons .active,
    &:focus-within .buttons .active {
      opacity: 1;
    }
  }

  .image {
    grid-area: a;
    position: relative;

    .loader {
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
    }

    .preview {
      height: 68px;
      width: 68px;
      display: block;
      border-radius: 8px;
      image-rendering: pixelated;
    }

    .favorite-mark {
      position: absolute;
      top: -6px;
      right: -6px;
    }

    .text {
      position: absolute;
      bottom: -5px;
      right: -6px;
      display: none;
      color: var(--menu-list-status-text-color);
      font-size: 12px;
      font-weight: 500;
      padding: 3px 8px;
      border-radius: 6px;

      &.visible {
        display: block;
      }
    }
  }

  .title {
    grid-area: b;
    align-self: flex-end;
    display: flex;
    align-items: center;

    .text {
      font-size: 20px;
      color: var(--menu-text-color);
      font-weight: 600;
    }
  }

  .subtitle {
    grid-area: d;
    font-size: 18px;
    color: var(--menu-text-dimmed-color);
    transition: color 120ms ease;
    align-self: flex-start;
  }

  .buttons {
    grid-area: c;
    display: flex;

    .active {
      display: flex;
      margin-right: 6px;
      opacity: 0;
      transition: opacity 120ms ease;
    }
  }
</style>
