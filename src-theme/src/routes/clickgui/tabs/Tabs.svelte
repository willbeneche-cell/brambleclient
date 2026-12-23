<script lang="ts">
    type Tab = {
        title: string;
        label: string;
    };

    let {tabs, activeTab = $bindable(0)}: {
        tabs: Tab[];
        activeTab?: number;
    } = $props();
</script>

<nav class="tabs" aria-label="ClickGUI">
    {#each tabs as tab, index (tab.title)}
        <button
                class="tab-button"
                aria-current={index === activeTab ? "page" : undefined}
                onclick={() => (activeTab = index)}
                type="button"
        >
            {tab.label}
        </button>
    {/each}
</nav>

<style lang="scss">
  .tabs {
    display: flex;
    align-items: center;
    gap: 2px;
    height: 36px;
    padding: 3px;
    border-radius: 9px;
    background-color: color-mix(in srgb, var(--clickgui-text-color) 12%, transparent);
  }

  .tab-button {
    display: flex;
    align-items: center;
    height: 30px;
    padding: 0 16px;
    border: none;
    border-radius: 6px;
    background-color: transparent;
    color: var(--clickgui-text-color);
    font-family: "Inter", sans-serif;
    font-size: 13px;
    font-weight: 500;
    white-space: nowrap;
    cursor: pointer;
    transition: background-color 120ms ease;

    &:hover:not([aria-current]) {
      background-color: var(--clickgui-category-hover-background-color);
    }

    &[aria-current] {
      background-color: var(--clickgui-tab-active-background-color);
      box-shadow: var(--clickgui-button-shadow);
      font-weight: 600;
    }
  }
</style>
