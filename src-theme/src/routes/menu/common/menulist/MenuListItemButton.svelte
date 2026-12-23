<script lang="ts">
    import ToolTip from "../ToolTip.svelte";
    import {createEventDispatcher} from "svelte";

    export let title: string;
    export let icon: string;

    const dispatch = createEventDispatcher();
</script>

<button class="button" type="button" aria-label={title} on:click={() => dispatch("click")}>
    <ToolTip text={title}/>
    <img class="icon" src="img/menu/icon-{icon}.svg" alt="">
</button>

<style lang="scss">
  .button {
    background-color: transparent;
    border: none;
    cursor: pointer;
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 48px;
    height: 48px;
    border-radius: 8px;
    transition: background-color 120ms ease, transform 140ms var(--ease-out);

    &:hover {
      background-color: var(--accent-fill-color);
    }

    &:active {
      background-color: var(--accent-fill-hover-color);
      transform: scale(0.97);
    }
  }

  .icon {
    height: 24px;
    width: 24px;
  }
</style>