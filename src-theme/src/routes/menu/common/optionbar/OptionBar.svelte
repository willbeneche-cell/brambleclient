<script lang="ts">
    import {fly} from "svelte/transition";
    import {motion} from "../../../../util/motion";
</script>

<div class="option-bar glass" in:fly|global={{duration: motion(180), x: 16}}>
    <slot />
</div>

<style lang="scss">
    .option-bar {
      position: relative;
      /* Its selects open over the list */
      z-index: 1;
      display: flex;
      align-items: center;
      column-gap: 24px;
      margin-bottom: 20px;
      padding: 12px;
      padding-right: 20px;
    }
</style>
