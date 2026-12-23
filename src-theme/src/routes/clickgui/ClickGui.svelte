<script lang="ts">
    import {onMount, tick} from "svelte";
    import type {Module as TModule} from "../../integration/types";
    import type {ModuleToggleEvent} from "../../integration/events";
    import {setItem} from "../../integration/persistent_storage";
    import {getCategories, getModules} from "../../integration/rest";
    import {listen} from "../../integration/ws";
    import {convertToSpacedString, spaceSeperatedNames} from "../../theme/theme_config";
    import {highlightModuleName} from "./clickgui_store";
    import Module from "./Module.svelte";
    import Search from "./Search.svelte";

    const CATEGORY_KEY = "clickgui.category";

    let modules = $state<TModule[]>([]);
    let categories = $state<Awaited<ReturnType<typeof getCategories>>>([]);
    let selectedCategory = $state("");
    let query = $state("");
    let selectedIndex = $state(0);
    let listElement: HTMLElement;

    const categoryModules = $derived(modules.filter(m => m.category === selectedCategory));

    // Cache lowercase names/aliases to avoid repeated toLowerCase() per keystroke.
    const searchableModules = $derived(modules.map(m => ({
        raw: m,
        terms: [m.name, ...m.aliases].map(term => term.toLowerCase()),
    })));
    const results = $derived.by(() => {
        if (!query) {
            return [];
        }

        const pureQuery = query.toLowerCase().replaceAll(" ", "");
        return searchableModules
            .filter(({terms}) => terms.some(term => term.includes(pureQuery)))
            .map(it => it.raw);
    });
    const searching = $derived(query !== "");
    const visibleModules = $derived(searching ? results : categoryModules);
    const enabledCount = $derived(visibleModules.filter(module => module.enabled).length);
    const scrollKey = $derived(`clickgui.scroll.${selectedCategory}`);

    // Every category opens where it was left
    $effect(() => {
        listElement.scrollTop = searching ? 0 : Number(localStorage.getItem(scrollKey));
    });

    function handleScroll() {
        if (!searching) {
            setItem(scrollKey, listElement.scrollTop.toString());
        }
    }

    function selectCategory(category: string) {
        query = "";
        selectedCategory = category;
        setItem(CATEGORY_KEY, category);
    }

    /**
     * Leaves the search and shows the module in the list of its category.
     */
    async function locate(module: TModule) {
        selectCategory(module.category);
        await tick();
        $highlightModuleName = module.name;
    }

    function showFallbackIcon(event: Event) {
        const image = event.currentTarget as HTMLImageElement;
        image.onerror = null;
        image.src = "img/clickgui/icon-client.svg";
    }

    onMount(async () => {
        modules = await getModules();
        categories = (await getCategories()).filter(({name}) => modules.some(m => m.category === name));

        const stored = categories.find(({name}) => name === localStorage.getItem(CATEGORY_KEY));
        selectedCategory = (stored ?? categories[0])?.name ?? "";
    });

    listen("moduleToggle", (e: ModuleToggleEvent) => {
        const mod = modules.find(m => m.name === e.moduleName);
        if (mod) {
            mod.enabled = e.enabled;
        }
    });
</script>

<svelte:window onmousedown={() => $highlightModuleName = null}/>

<div class="clickgui">
    <nav class="categories" aria-label="Module categories">
        {#each categories as {name, icon} (name)}
            <button
                    type="button"
                    class="category"
                    title={name}
                    aria-current={!searching && name === selectedCategory ? "true" : undefined}
                    onclick={() => selectCategory(name)}
            >
                <img
                        class="icon"
                        src={icon ?? `img/clickgui/icon-${name.toLowerCase()}.svg`}
                        alt=""
                        onerror={showFallbackIcon}
                />
                <span class="label">{name}</span>
            </button>
        {/each}
    </nav>

    <div class="content">
        <Search {results} bind:query bind:selectedIndex onlocate={locate}/>

        <div class="heading">
            <h2>{searching ? "Search results" : selectedCategory || "Modules"}</h2>
            {#if visibleModules.length > 0}
                <span>{enabledCount} of {visibleModules.length} enabled</span>
            {/if}
        </div>

        <div class="modules" bind:this={listElement} onscroll={handleScroll}>
            {#each visibleModules as module, index (module.name)}
                <Module
                        name={module.name}
                        enabled={module.enabled}
                        description={module.description}
                        aliases={module.aliases}
                        category={searching ? module.category : undefined}
                        selected={searching && index === selectedIndex}
                        onlocate={() => locate(module)}
                />
            {/each}

            {#if searching && results.length === 0}
                <p class="placeholder">No modules found for "{query}"</p>
            {/if}
        </div>

        <div class="visually-hidden" role="status">
            {#if searching && results.length > 0}
                {@const {name, enabled} = results[selectedIndex]}
                {$spaceSeperatedNames ? convertToSpacedString(name) : name}, {enabled ? "enabled" : "disabled"},
                {selectedIndex + 1} of {results.length}
            {/if}
        </div>
    </div>
</div>

<style lang="scss">
  .clickgui {
    display: grid;
    grid-template-columns: 184px minmax(0, 1fr);
    grid-template-rows: minmax(0, 1fr);
    height: 100%;
  }

  .categories {
    display: flex;
    flex-direction: column;
    row-gap: 2px;
    padding: 12px 10px;
    overflow: hidden auto;

    &::-webkit-scrollbar {
      width: 0;
    }
  }

  .category {
    flex: 0 0 auto;
    position: relative;
    display: grid;
    grid-template-columns: 20px minmax(0, 1fr);
    align-items: center;
    column-gap: 12px;
    height: 40px;
    padding: 0 12px;
    border: none;
    border-radius: 8px;
    background-color: transparent;
    color: var(--clickgui-text-color);
    font-family: "Inter", sans-serif;
    font-size: 14px;
    font-weight: 500;
    text-align: left;
    cursor: pointer;
    transition: background-color 120ms ease;

    /* Marks the current category next to its color */
    &::before {
      content: "";
      position: absolute;
      top: 11px;
      bottom: 11px;
      left: 0;
      width: 3px;
      border-radius: 2px;
      background-color: var(--accent-color);
      opacity: 0;
      transform: scaleY(0.4);
      transition: opacity 120ms ease, transform 160ms var(--ease-out);
    }

    .icon {
      justify-self: center;
      width: 18px;
      height: 18px;
      object-fit: contain;
    }

    .label {
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    &:hover {
      background-color: var(--clickgui-category-hover-background-color);
    }

    &[aria-current] {
      background-color: var(--clickgui-category-active-background-color);
      box-shadow: var(--clickgui-button-shadow);
      font-weight: 600;

      &::before {
        opacity: 1;
        transform: none;
      }
    }
  }

  .content {
    display: flex;
    flex-direction: column;
    min-width: 0;
    padding-top: 12px;
    border-left: solid 1px var(--clickgui-divider-color);
    background-color: var(--clickgui-content-background-color);
  }

  .heading {
    flex: 0 0 auto;
    display: flex;
    align-items: baseline;
    justify-content: space-between;
    column-gap: 14px;
    padding: 16px 18px 10px;

    h2 {
      color: var(--clickgui-text-color);
      font-size: 20px;
      font-weight: 600;
      letter-spacing: -0.025em;
      line-height: 1.2;
    }

    span {
      color: var(--clickgui-text-dimmed-color);
      font-size: 13px;
      font-variant-numeric: tabular-nums;
      white-space: nowrap;
    }
  }

  .modules {
    position: relative;
    flex: 1;
    min-height: 0;
    border-top: solid 1px var(--clickgui-divider-color);
    overflow: hidden auto;
    overflow-anchor: none;

    &::-webkit-scrollbar {
      width: 8px;
    }
  }

  .placeholder {
    padding: 20px 18px;
    color: var(--clickgui-text-dimmed-color);
    font-size: 14px;
    overflow-wrap: anywhere;
  }

  @container clickgui-window (max-width: 640px) {
    .clickgui {
      grid-template-columns: 56px minmax(0, 1fr);
    }

    .categories {
      padding: 10px 8px;
    }

    .category {
      grid-template-columns: minmax(0, 1fr);
      padding: 0;

      /* Still the name of the button for assistive technology */
      .label {
        position: absolute;
        width: 1px;
        height: 1px;
        clip-path: inset(50%);
      }
    }

    .heading {
      padding: 12px 14px 8px;

      h2 {
        font-size: 17px;
      }
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .category::before {
      transition: none;
    }
  }
</style>
