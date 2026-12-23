<script lang="ts">
    import {createEventDispatcher} from "svelte";

    const dispatch = createEventDispatcher();
</script>

<div class="removable-item">
    <slot/>

    <button type="button" class="button-remove" title="Remove" aria-label="Remove" on:click={() => dispatch("remove")}>
        <img src="img/clickgui/icon-cross.svg" alt="">
    </button>
</div>

<style lang="scss">
  .removable-item {
    display: grid;
    grid-template-columns: minmax(0, 1fr) max-content;
    column-gap: 5px;
    align-items: center;
  }

  .button-remove {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 28px;
    height: 28px;
    border: none;
    border-radius: 7px;
    background-color: transparent;
    cursor: pointer;

    &:hover {
      background-color: var(--surface-hover-color);
    }

    img {
      width: 10px;
      height: 10px;
    }
  }
</style>
