<script lang="ts">
    import ToolTip from "../ToolTip.svelte";
    import {createEventDispatcher} from "svelte";

    export let title: string;
    export let icon: string;

    const dispatch = createEventDispatcher();
</script>

<button type="button" class="icon-button" aria-label={title} on:click={() => dispatch("click")}>
    <ToolTip text={title}/>

    <img src="img/menu/icon-{icon}.svg" alt="">
</button>

<style lang="scss">
  .icon-button {
    position: relative;
    height: 48px;
    width: 48px;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 0;
    border: none;
    border-radius: 8px;
    background-color: transparent;
    cursor: pointer;
    transition: background-color 120ms ease, transform 140ms var(--ease-out);

    &:hover {
      background-color: var(--menu-hover-color);
    }

    &:active {
      background-color: var(--menu-pressed-color);
      transform: scale(0.97);
    }

    img {
      width: 20px;
      height: 20px;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .icon-button {
      transition: none;
    }
  }
</style>
