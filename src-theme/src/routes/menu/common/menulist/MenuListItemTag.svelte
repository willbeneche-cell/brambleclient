<script lang="ts">
    export let text: string;
</script>

<div class="tag">
    {text}
</div>

<style lang="scss">

  .tag {
    background-color: var(--menu-list-tag-background-color);
    color: var(--menu-text-color);
    font-size: 14px;
    padding: 3px 9px;
    border-radius: 6px;
    margin-left: 10px;
  }
</style>
