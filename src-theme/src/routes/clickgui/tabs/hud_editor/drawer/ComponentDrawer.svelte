<script lang="ts">
    import type {HudComponentCatalogEntry, Metadata} from "../../../../../integration/types";
    import {onMount, tick} from "svelte";
    import {addComponent, getComponentCatalog, getMetadata} from "../../../../../integration/rest";
    import DrawerHudComponent from "./DrawerHudComponent.svelte";
    import {fly} from "svelte/transition";
    import {escapeLayer} from "../../../../../integration/escape";
    import {motion} from "../../../../../util/motion";

    let metadata: Metadata;

    let drawerShown = $state(false);
    let components: HudComponentCatalogEntry[] = $state([]);
    let filteredComponents: HudComponentCatalogEntry[] = $state([]);
    let drawerElement: HTMLElement | null = $state(null);
    let searchInput: HTMLInputElement | null = $state(null);
    let query = $state("");

    onMount(async () => {
        metadata = await getMetadata();
        await refreshComponents();
    });

    async function refreshComponents() {
        components = (await getComponentCatalog(metadata.id)).sort((a, b) => a.name.localeCompare(b.name));
        filteredComponents = components.filter(c => c.name.toLowerCase().includes(query.toLowerCase()));
    }

    function handleWindowClick(e: MouseEvent) {
        if (!e.target || !drawerElement) return;

        if (!drawerElement.contains(e.target as HTMLBRElement)) {
            drawerShown = false;
        }
    }

    function handleSearch() {
        filteredComponents = components.filter(c => c.name.toLowerCase().includes(query.toLowerCase()));
    }

    async function toggleDrawer() {
        drawerShown = !drawerShown;
        query = "";

        if (drawerShown) {
            await refreshComponents();
            await tick();
            searchInput?.focus();
        }
    }

    async function handleAddComponent(component: HudComponentCatalogEntry) {
        await addComponent(component.id);
        if (component.singleton) {
            component.canAdd = false;
        }
        drawerShown = false;
        query = "";
    }

    const layer = escapeLayer(() => {
        drawerShown = false;
        query = "";
    });
    $effect(() => layer.setOpen(drawerShown));
</script>

<svelte:window onclick={handleWindowClick}/>

<div class="component-drawer" bind:this={drawerElement}>
    <button type="button" class="button-toggle-drawer" aria-expanded={drawerShown} onclick={toggleDrawer}>Add component</button>

    {#if drawerShown}
        <div class="drawer glass" transition:fly={{ y: -6, duration: motion(120) }}>
            <input bind:this={searchInput} type="text" class="input-search" placeholder="Search components"
                   aria-label="Search components" spellcheck="false" bind:value={query}
                   oninput={handleSearch}>

            <div class="component-list">
                {#if filteredComponents.length !== 0}
                    {#each filteredComponents as c}
                        <DrawerHudComponent component={c} onselect={handleAddComponent}/>
                    {/each}
                {:else}
                    <p class="no-results">No components found</p>
                {/if}
            </div>
        </div>
    {/if}
</div>

<style lang="scss">
  @use "../../../setting-layout" as *;

  .component-drawer {
    position: relative;
    flex: 0 0 auto;
  }

  .button-toggle-drawer {
    @include button;
  }

  .drawer {
    position: absolute;
    top: 50px;
    right: -8px;
    width: 380px;
    overflow: hidden;
    background-color: var(--glass-popup-color);
    box-shadow: var(--glass-popup-shadow);
  }

  .input-search {
    width: 100%;
    height: 42px;
    padding: 0 14px;
    border: none;
    border-bottom: solid 1px var(--clickgui-divider-color);
    background-color: transparent;
    color: var(--clickgui-text-color);
    font-family: "Inter", sans-serif;
    font-size: 14px;

    &::placeholder {
      color: var(--clickgui-text-dimmed-color);
    }
  }

  .component-list {
    max-height: min(400px, var(--content-height) - 130px);
    overflow: hidden auto;

    &::-webkit-scrollbar {
      width: 6px;
    }
  }

  .no-results {
    padding: 14px;
    color: var(--clickgui-text-dimmed-color);
    font-size: 13px;
  }
</style>
