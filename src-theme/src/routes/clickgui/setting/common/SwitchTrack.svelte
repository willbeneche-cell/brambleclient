<script lang="ts">
    export let checked: boolean;
</script>

<span class="switch-track" class:checked aria-hidden="true"></span>

<style lang="scss">
  .switch-track {
    position: relative;
    flex: 0 0 auto;
    width: 38px;
    height: 22px;
    border-radius: 11px;
    background-color: var(--clickgui-switch-track-color);
    box-shadow: inset 0 1px 2px color-mix(in srgb, #101722 28%, transparent);
    transition: background-color 140ms ease;

    /* The thumb */
    &::before {
      content: "";
      position: absolute;
      top: 3px;
      left: 3px;
      width: 16px;
      height: 16px;
      border-radius: 50%;
      background-color: var(--clickgui-switch-thumb-color);
      box-shadow: 0 1px 2px color-mix(in srgb, #101722 45%, transparent);
      transition: transform 160ms var(--ease-out);
    }

    /* A stroke that only shows while it is on, so the state does not depend on the color */
    &::after {
      content: "";
      position: absolute;
      top: 7px;
      left: 9px;
      width: 2px;
      height: 8px;
      border-radius: 1px;
      background-color: var(--clickgui-switch-thumb-color);
      opacity: 0;
      transition: opacity 140ms ease;
    }

    &.checked {
      background-color: var(--clickgui-switch-track-active-color);

      &::before {
        transform: translateX(16px);
      }

      &::after {
        opacity: 1;
      }
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .switch-track::before {
      transition: none;
    }
  }
</style>
