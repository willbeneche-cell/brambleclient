<script lang="ts">
    import Header from "./header/Header.svelte";
    import {fly} from "svelte/transition";
    import {motion} from "../../../util/motion";
</script>

<div class="menu">
    <div in:fly|global={{duration: motion(180), y: -10}}>
        <Header/>
    </div>

    <div class="menu-wrapper">
        <slot/>
    </div>
</div>

<style lang="scss">
  @use "zoom" as *;

  .menu {
    @include menu-zoom;
    padding: 44px 50px;
    display: flex;
    flex-direction: column;
    // Not sized in vh, which not every browser scales with zoom
    position: fixed;
    inset: 0;
  }

  .menu-wrapper {
    flex: 1;
    display: flex;
    flex-direction: column;
    min-height: 0;
    will-change: transform;
  }
</style>
