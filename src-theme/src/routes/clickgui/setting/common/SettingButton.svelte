<script lang="ts">
    export let value: string;
</script>

<button type="button" class="setting-button" on:click>{value}</button>

<style lang="scss">
  @use "../../setting-layout" as *;

  .setting-button {
    @include button;
    width: 100%;
  }
</style>
