<script lang="ts">
    import {createEventDispatcher} from "svelte";

    export let expanded: boolean;
    /** What it expands */
    export let label: string;
    /** Takes the clicks on the whole line it is in, which has to be positioned */
    export let cover = false;

    const dispatch = createEventDispatcher();

    function handleClick() {
        expanded = !expanded;
        dispatch("click");
    }
</script>

<button type="button" class="arrow" class:cover aria-label={label} aria-expanded={expanded} on:click={handleClick}>
    <span class="icon"></span>
</button>

<style lang="scss">
  @use "../../setting-layout" as *;

  .arrow {
    flex: 0 0 auto;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 32px;
    height: 32px;
    border: none;
    border-radius: 7px;
    background-color: transparent;
    color: var(--clickgui-text-dimmed-color);
    cursor: pointer;
    transition: background-color 120ms ease;

    &.cover {
      height: 28px;

      &::before {
        content: "";
        position: absolute;
        inset: 0;
      }
    }

    &:hover,
    &[aria-expanded="true"] {
      color: var(--clickgui-text-color);
    }

    &:hover {
      background-color: var(--surface-hover-color);
    }
  }

  .icon {
    @include masked-icon("clickgui/icon-settings-expand", 11px);
    transform: rotate(-90deg);
    transition: transform 150ms var(--ease-out);

    .arrow[aria-expanded="true"] & {
      transform: none;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .icon {
      transition: none;
    }
  }
</style>
