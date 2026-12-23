<script lang="ts">
    import {fade} from "svelte/transition";
    import {escapeLayer} from "../../../../../integration/escape";

    export let closeOnInternalClick: boolean;

    let expanded = false;
    let selectElement: HTMLElement;
    let headerElement: HTMLElement;

    function handleWindowClick(e: MouseEvent) {
        if (!selectElement.contains(e.target as Node)) {
            expanded = false;
        }
    }

    function handleSelectClick(e:MouseEvent) {
        if (closeOnInternalClick) {
            expanded = !expanded;
        } else {
            if (!expanded) {
                expanded = true;
            } else {
                expanded = !headerElement.contains(e.target as Node);
            }
        }
    }

    const layer = escapeLayer(() => expanded = false);
    $: layer.setOpen(expanded);
</script>

<svelte:window on:click={handleWindowClick}/>

<!-- svelte-ignore a11y-click-events-have-key-events -->
<!-- svelte-ignore a11y-no-static-element-interactions -->
<div class="select" class:expanded bind:this={selectElement} on:click={handleSelectClick}>
    <div class="header" bind:this={headerElement}>
        <span class="title">
            <slot name="title"/>
        </span>
        <img src="img/menu/icon-select-arrow.svg" alt="">
    </div>
    {#if expanded}
        <div class="options glass" transition:fade|global={{ duration: 140 }}>
            <slot name="options"></slot>
        </div>
    {/if}
</div>

<style lang="scss">
  .select {
    cursor: pointer;
    min-width: 230px;
    position: relative;
  }

  .header {
    display: flex;
    column-gap: 16px;
    align-items: center;
    justify-content: space-between;
    height: 60px;
    padding: 0 18px;
    border: solid 1px var(--control-border-color);
    border-radius: 8px;
    background-color: var(--menu-select-header-background-color);
    transition: border-color 120ms ease;

    &:hover,
    .expanded & {
      border-color: var(--accent-color);
    }

    .title {
      color: var(--menu-text-color);
      font-size: 19px;
      font-weight: 500;
      white-space: nowrap;
    }

    img {
      transition: transform 150ms var(--ease-out);

      .expanded & {
        transform: scaleY(-1);
      }
    }
  }

  .options {
    position: absolute;
    top: calc(100% + 6px);
    z-index: 1000;
    width: 100%;
    max-height: 250px;
    padding: 6px;
    border-radius: 8px;
    overflow: hidden auto;
    background-color: var(--menu-select-options-background-color);
    box-shadow: var(--glass-popup-shadow);
  }

  @media (prefers-reduced-motion: reduce) {
    .header img {
      transition: none;
    }
  }
</style>
