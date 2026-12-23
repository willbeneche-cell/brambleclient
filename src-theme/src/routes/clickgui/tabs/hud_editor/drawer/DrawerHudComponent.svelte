<script lang="ts">

    import type {HudComponentCatalogEntry} from "../../../../../integration/types";
    import {convertToSpacedString, spaceSeperatedNames} from "../../../../../theme/theme_config";

    interface Props {
        component: HudComponentCatalogEntry,
        onselect: (component: HudComponentCatalogEntry) => void
    }

    const {component, onselect}: Props = $props();
</script>

<button
        type="button"
        class="drawer-hud-component"
        disabled={!component.canAdd}
        onclick={() => onselect(component)}
>
    <span class="name">{$spaceSeperatedNames ? convertToSpacedString(component.name) : component.name}</span>
    <span class="description">{component.description}</span>
</button>

<style lang="scss">
  .drawer-hud-component {
    display: block;
    width: 100%;
    padding: 9px 14px;
    border: none;
    background-color: transparent;
    font-family: "Inter", sans-serif;
    text-align: left;
    cursor: pointer;

    &:focus-visible {
      outline-offset: -2px;
    }

    &:not(:disabled):hover {
      background-color: var(--accent-fill-color);
    }

    &:disabled {
      opacity: 0.5;
      cursor: default;
    }
  }

  .name {
    display: block;
    margin-bottom: 2px;
    color: var(--clickgui-text-color);
    font-size: 14px;
    font-weight: 600;
  }

  .description {
    display: block;
    color: var(--clickgui-text-dimmed-color);
    font-size: 13px;
    line-height: 1.35;
  }
</style>
