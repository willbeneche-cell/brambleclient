<script lang="ts">
    import {createEventDispatcher} from "svelte";
    import SwitchTrack from "../../../clickgui/setting/common/SwitchTrack.svelte";

    export let value: boolean;
    export let title: string;

    const dispatch = createEventDispatcher();
</script>

<label class="switch-setting">
    <input type="checkbox" role="switch" bind:checked={value} on:change={() => dispatch("change")}/>
    <SwitchTrack checked={value}/>
    <span class="title">{title}</span>
</label>

<style lang="scss">
  .switch-setting {
    position: relative;
    display: flex;
    align-items: center;
    column-gap: 14px;
    cursor: pointer;

    :global(.switch-track) {
      zoom: 1.25;
    }
  }

  .title {
    color: var(--menu-text-color);
    font-size: 19px;
    font-weight: 500;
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
</style>
