<script lang="ts">
    import {createEventDispatcher} from "svelte";
    import TitleButtonIcon from "./TitleButtonIcon.svelte";

    export let title: string;
    export let icon: string;
    /** Takes up half of a column, for what is not about joining a world */
    export let compact = false;

    const dispatch = createEventDispatcher();
</script>

<!-- svelte-ignore a11y-no-static-element-interactions -->
<div class="main-button" class:compact on:mouseenter={() => dispatch("mouseenter")}>
    <button type="button" class="action" on:click={() => dispatch("click")}>
        <span class="icon">
            <TitleButtonIcon {icon} />
        </span>
        <span class="label">{title}</span>
    </button>

    <slot/>
</div>

<style lang="scss">
  .main-button {
    position: relative;
    grid-row: span 2;
    min-width: 0;

    &:not(:first-child) {
      border-left: solid 1px var(--border-color);
    }

    &.compact {
      grid-row: auto;
    }

    :global(.compact) + &.compact {
      border-top: solid 1px var(--border-color);
    }
  }

  .action {
    position: relative;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    width: 100%;
    height: 100%;
    padding: 34px 36px 30px;
    border: none;
    background-color: transparent;
    color: var(--menu-text-color);
    font-family: "Inter", sans-serif;
    font-size: 40px;
    font-weight: 600;
    letter-spacing: -0.035em;
    line-height: 1.15;
    text-align: left;
    cursor: pointer;
    transition: background-color 140ms ease;

    /* Tells the hovered button apart without relying on the shade of the glass */
    &::after {
      content: "";
      position: absolute;
      right: 0;
      bottom: 0;
      left: 0;
      height: 3px;
      background-color: var(--accent-color);
      transform: scaleX(0);
      transform-origin: left;
      transition: transform 200ms var(--ease-out);
    }

    &:focus-visible {
      outline-offset: -6px;
    }

    &:hover,
    &:focus-visible {
      background-color: var(--menu-raised-color);

      &::after {
        transform: scaleX(1);
      }
    }

    &:active {
      background-color: var(--menu-pressed-color);
    }
  }

  .icon {
    flex: 0 0 auto;
    width: 52px;
    height: 52px;
    color: var(--accent-text-color);
  }

  .label {
    max-width: 100%;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .compact .action {
    flex-direction: row;
    justify-content: flex-start;
    align-items: center;
    column-gap: 20px;
    padding: 0 32px;
    font-size: 26px;
    letter-spacing: -0.02em;

    .icon {
      width: 32px;
      height: 32px;
    }
  }

  @container title-screen (max-width: 800px) {
    .main-button:not(:first-child) {
      border-top: solid 1px var(--border-color);
      border-left: none;
    }

    .action,
    .compact .action {
      flex-direction: row;
      justify-content: flex-start;
      align-items: center;
      column-gap: 20px;
      padding: 0 28px;
      font-size: 28px;

      .icon {
        width: 34px;
        height: 34px;
      }
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .action::after {
      transition: none;
    }
  }
</style>
