<script lang="ts">
    import {fade, fly} from "svelte/transition";
    import {createEventDispatcher} from "svelte";
    import {portal} from "../../../../integration/util";
    import {escapeLayer} from "../../../../integration/escape";
    import {motion} from "../../../../util/motion";

    export let title: string;
    export let visible: boolean;

    const dispatch = createEventDispatcher();

    function handleClick() {
        dispatch("close");
        visible = false;
    }

    const layer = escapeLayer(handleClick);
    $: layer.setOpen(visible);
</script>

{#if visible}
    <div class="modal-wrapper" transition:fade|global={{duration: 140}} use:portal>
        <div class="modal glass" in:fly|global={{duration: motion(180), y: -10}} out:fade|global={{duration: 120}}>
            <button type="button" class="button-modal-close" aria-label="Close" on:click={handleClick}>
                <img src="img/menu/icon-close.svg" alt="">
            </button>

            <div class="title">{title}</div>

            <div class="content">
                <slot />
            </div>
        </div>
    </div>
{/if}

<style lang="scss">

  @use "../zoom" as *;

  .modal-wrapper {
    position: fixed;
    top: 0;
    left: 0;
    width: 100vw;
    height: 100vh;
    background-color: var(--menu-modal-backdrop-color);
    z-index: 999;
  }

  .modal {
    @include menu-zoom;
    background-color: var(--menu-modal-background-color);
    min-width: 500px;
    position: fixed;
    left: 50%;
    top: 50%;
    transform: translate(-50%, -50%);
    padding: 40px;
    display: flex;
    flex-direction: column;
  }

  .title {
    color: var(--menu-text-color);
    font-size: 30px;
    font-weight: 600;
    margin: 0 60px 40px 0;
    padding-left: 16px;
    border-left: solid 4px var(--menu-modal-title-accent-color);
  }

  .content {
    display: flex;
    flex-direction: column;
    row-gap: 40px;
  }

  .button-modal-close {
    height: 40px;
    width: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: transparent;
    border: none;
    border-radius: 8px;
    cursor: pointer;
    top: 20px;
    right: 20px;
    position: fixed;
    transition: background-color 120ms ease;

    &:hover {
      background-color: var(--menu-modal-close-hover-background-color);
    }
  }
</style>
