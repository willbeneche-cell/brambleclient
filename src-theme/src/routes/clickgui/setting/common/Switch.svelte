<script lang="ts">
    import {createEventDispatcher} from "svelte";
    import SwitchTrack from "./SwitchTrack.svelte";

    export let value: boolean;
    export let name: string;

    const dispatch = createEventDispatcher();
</script>

<label class="switch-container">
    <input type="checkbox" role="switch" bind:checked={value} on:change={() => dispatch("change")}/>
    <SwitchTrack checked={value}/>
    <span class="name">{name}</span>
</label>

<style lang="scss">
  @use "../../setting-layout" as *;

  .switch-container {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: space-between;
    column-gap: 12px;
    min-height: 28px;
    cursor: pointer;
  }

  /* Stays focusable, the track stands in for it */
  input {
    position: absolute;
    opacity: 0;
    pointer-events: none;
  }

  input:focus-visible + :global(.switch-track) {
    outline: solid 2px var(--focus-color);
    outline-offset: 1px;
  }

  /* Leaves the switch in line with the other controls */
  .name {
    @include label;
    order: -1;
  }
</style>
