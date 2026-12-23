<script lang="ts">
    import {createEventDispatcher} from "svelte";
    import ToolTip from "../../common/ToolTip.svelte";
    import TitleButtonIcon from "./TitleButtonIcon.svelte";

    export let title: string;
    export let icon: string;

    const dispatch = createEventDispatcher();
</script>

<button type="button" class="child-button" on:click={() => dispatch("click")}>
    <ToolTip text="Join Realms server" />

    <span class="icon">
        <TitleButtonIcon {icon} />
    </span>
    {title}
</button>

<style lang="scss">
    .child-button {
      position: absolute;
      top: 34px;
      right: 34px;
      display: flex;
      align-items: center;
      column-gap: 12px;
      height: 52px;
      padding: 0 20px 0 16px;
      border: solid 1px var(--control-border-color);
      border-radius: 8px;
      background-color: var(--menu-hover-color);
      color: var(--menu-text-color);
      font-family: "Inter", sans-serif;
      font-size: 20px;
      font-weight: 500;
      cursor: pointer;
      transition: background-color 120ms ease, border-color 120ms ease, transform 140ms var(--ease-out);

      &:hover {
        border-color: var(--accent-color);
        background-color: var(--menu-child-button-background-color);
      }

      &:active {
        background-color: var(--menu-child-button-hover-background-color);
        transform: scale(0.97);
      }

      @container title-screen (max-width: 800px) {
        top: calc(50% - 26px);
        right: 20px;
      }
    }

    .icon {
      flex: 0 0 auto;
      width: 24px;
      height: 24px;
      color: var(--accent-color);
    }

    @media (prefers-reduced-motion: reduce) {
      .child-button {
        transition: none;
      }
    }
</style>
