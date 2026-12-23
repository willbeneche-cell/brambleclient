<script lang="ts">
    import {slide} from "svelte/transition";
    import {createEventDispatcher} from "svelte";
    import GenericSelect from "./GenericSelect.svelte";
    import {motion} from "../../../../../util/motion";

    export let options: string[];
    export let values: string[];
    export let title: string;

    const dispatch = createEventDispatcher<{
        change: { values: string[] }
    }>();

    function handleOptionClick(o: string) {
        if (values.includes(o)) {
            values = values.filter(v => v !== o);
        } else {
            values = [...values, o]
        }
        dispatch("change", {values});
    }
</script>

<!-- svelte-ignore a11y-click-events-have-key-events -->
<!-- svelte-ignore a11y-no-static-element-interactions -->
<GenericSelect closeOnInternalClick={false}>
    <svelte:fragment slot="title">
        {title}
    </svelte:fragment>

    <svelte:fragment slot="options">
        {#each options as o}
            <div on:click={() => handleOptionClick(o)} class="option" class:active={values.includes(o)}
                 transition:slide|global={{ duration: motion(140) }}>
                <span>{o}</span>
            </div>
        {/each}
    </svelte:fragment>
</GenericSelect>

<style lang="scss">

  .option {
    font-weight: 500;
    color: var(--menu-text-color);
    position: relative;
    font-size: 18px;
    padding: 11px 12px 11px 38px;
    border-radius: 6px;
    transition: background-color 120ms ease;

    &:hover {
      background-color: var(--accent-fill-color);
    }

    &.active {
      color: var(--accent-text-color);
      font-weight: 600;

      &::before {
        content: "";
        position: absolute;
        top: calc(50% - 7px);
        left: 12px;
        width: 14px;
        height: 14px;
        background-color: currentColor;
        mask: url("/img/menu/icon-tick.svg") center / contain no-repeat;
      }
    }
  }
</style>
