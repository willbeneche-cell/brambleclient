<script lang="ts">
    import type {BindAction} from "../../../../integration/types";

    export let choices: BindAction[];
    export let chosen: typeof choices[number];
    export let onchange: () => any;

    /**
     * Switch item among {@link choices}.
     */
    function switchAction() {
        const currentIndex = choices.indexOf(chosen);
        if (currentIndex === -1) {
            throw new Error("Unexpected action: " + chosen);
        }

        const nextIndex = (currentIndex + 1) % choices.length;
        chosen = choices[nextIndex];

        onchange();
    }
</script>

<button type="button" title="Switch how the key activates it" on:click={switchAction}>{chosen}</button>

<style lang="scss">
  @use "../../setting-layout" as *;

  button {
    @include button;
    flex: 0 0 72px;
  }
</style>
