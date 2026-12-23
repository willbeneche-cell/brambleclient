<script lang="ts">
    import {createEventDispatcher} from "svelte";

    export let title: string;
    export let icon: string;
    export let disabled = false;

    const dispatch = createEventDispatcher();
</script>

<button type="button" class="icon-text-button" on:click={() => dispatch("click")} {disabled}>
    <img src="img/menu/{icon}" alt="">
    {title}
</button>

<style lang="scss">
    .icon-text-button {
      display: flex;
      align-items: center;
      column-gap: 11px;
      height: 48px;
      padding: 0 18px 0 16px;
      border: none;
      border-radius: 8px;
      background-color: transparent;
      color: var(--menu-text-color);
      font-family: "Inter", sans-serif;
      font-size: 18px;
      font-weight: 500;
      white-space: nowrap;
      transition: opacity 120ms ease, background-color 120ms ease, transform 140ms var(--ease-out);

      img {
        width: 20px;
        height: 20px;
      }

      &:not([disabled]) {
        cursor: pointer;

        &:hover {
          background-color: var(--menu-hover-color);
        }

        &:active {
          background-color: var(--menu-pressed-color);
          transform: scale(0.97);
        }
      }

      &[disabled] {
        opacity: .5;
      }
    }

    @media (prefers-reduced-motion: reduce) {
      .icon-text-button {
        transition: none;
      }
    }
</style>
