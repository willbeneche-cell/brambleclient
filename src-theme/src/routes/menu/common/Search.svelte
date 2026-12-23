<script lang="ts">
    import {createEventDispatcher} from "svelte";
    import {escapeLayer} from "../../../integration/escape";

    let value = "";

    const dispatch = createEventDispatcher<{
        search: { query: string }
    }>();

    const layer = escapeLayer(() => {
        value = "";
        dispatch("search", {query: value});
    });
    $: layer.setOpen(value !== "");
</script>

<label class="search">
    <img src="img/menu/icon-search.svg" alt="">
    <input type="text" placeholder="Search..." aria-label="Search" bind:value={value}
           on:input={() => dispatch("search", {query: value})} spellcheck="false">
</label>

<style lang="scss">
  .search {
    flex: 1;
    display: flex;
    align-items: center;
    column-gap: 14px;
    min-width: 0;
    height: 60px;
    padding: 0 20px;
    border: solid 1px var(--control-border-color);
    border-radius: 8px;
    background-color: var(--menu-search-background-color);

    &:focus-within {
      border-color: var(--menu-search-border-color);
      box-shadow: 0 0 0 3px var(--accent-glow-color);
    }

    img {
      width: 22px;
      height: 22px;
    }
  }

  input {
    flex: 1;
    min-width: 0;
    border: none;
    background-color: transparent;
    color: var(--menu-text-color);
    font-family: "Inter", sans-serif;
    font-size: 20px;

    &::placeholder {
      color: var(--menu-text-dimmed-color);
    }
  }
</style>
