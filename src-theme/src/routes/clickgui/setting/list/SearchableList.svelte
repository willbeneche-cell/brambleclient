<script lang="ts">
    import VirtualList from "./VirtualList.svelte";
    import type {NamedItem} from "../../../../integration/types.ts";
    import {escapeLayer} from "../../../../integration/escape";

    export let items: NamedItem[];

    let searchQuery = "";
    let renderedItems: NamedItem[] = items;

    $: {
        const queryParts = searchQuery.toLowerCase().match(/\S+/g) ?? [];

        renderedItems = items.filter(item => {
            const name = item.name.toLowerCase();
            return queryParts.every(part => name.includes(part));
        });
    }

    const layer = escapeLayer(() => searchQuery = "");
    $: layer.setOpen(searchQuery !== "");
</script>

<div class="list-item-list">
    <input type="text" placeholder="Search" aria-label="Search" class="search-input" bind:value={searchQuery} spellcheck="false">
    <div class="results">
        <VirtualList items={renderedItems} let:item>
            <slot item={item} />
        </VirtualList>
    </div>
</div>

<style lang="scss">
  @use "../../setting-layout" as *;

  .results {
    position: relative;
    height: 200px;
    min-height: 100px;
    max-height: 500px;
    overflow: hidden auto;
  }

  .search-input {
    @include field;
    margin: 5px 0;
  }
</style>
