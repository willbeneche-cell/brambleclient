<script lang="ts">
    export let vertical = false;
</script>

<div class="button-container glass" class:vertical>
    <slot />
</div>

<style lang="scss">
    .button-container {
      display: flex;
      column-gap: 2px;
      width: max-content;
      padding: 6px;

      &.vertical {
        flex-direction: column;
        row-gap: 2px;
      }
    }
</style>
