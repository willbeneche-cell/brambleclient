<script lang="ts">
    import MainButton from "./buttons/MainButton.svelte";
    import ChildButton from "./buttons/ChildButton.svelte";
    import ButtonContainer from "../common/buttons/ButtonContainer.svelte";
    import IconTextButton from "../common/buttons/IconTextButton.svelte";
    import IconButton from "../common/buttons/IconButton.svelte";
    import {
        exitClient,
        getClientUpdate,
        openScreen,
        toggleBackgroundShaderEnabled,
        toggleBasicMode
    } from "../../../integration/rest";
    import {fly} from "svelte/transition";
    import {onMount} from "svelte";
    import {notification} from "../common/header/notification_store";
    import {escapeLayer} from "../../../integration/escape";
    import {BRAND_NAME} from "../../../theme/theme_config";
    import {prefetchServers} from "../multiplayer/server_store";
    import {motion} from "../../../util/motion";

    const motionDuration = motion(180);

    let regularButtonsShown = true;
    let clientButtonsShown = false;

    onMount(() => {
        setTimeout(async () => {
            const clientUpdate = await getClientUpdate();

            if (clientUpdate.update) {
                notification.set({
                    title: `${BRAND_NAME} ${clientUpdate.update.clientVersion} has been released!`,
                    message: `Install it with ${BRAND_NAME} Launcher.`,
                    error: false,
                    delay: 99999999
                });
            }
        }, 2000);
    });

    function toggleButtons() {
        if (clientButtonsShown) {
            clientButtonsShown = false;
            regularButtonsShown = true;
        } else {
            regularButtonsShown = false;
            clientButtonsShown = true;
        }
    }

    const layer = escapeLayer(toggleButtons);
    $: layer.setOpen(clientButtonsShown);
</script>

<div class="title-screen">
    <h1 class="visually-hidden">{BRAND_NAME}</h1>

    <div class="menu-area">
        <section class="main-menu glass" aria-label="Main menu" in:fly|global={{duration: motionDuration, y: 12}}>
            {#if regularButtonsShown}
                <div class="main-buttons" in:fly={{duration: motionDuration, x: -16}}>
                    <MainButton title="Singleplayer" icon="singleplayer" on:click={() => openScreen("singleplayer")}/>
                    <MainButton title="Multiplayer" icon="multiplayer"
                                on:mouseenter={prefetchServers}
                                on:click={() => openScreen("multiplayer")}>
                        <ChildButton title="Realms" icon="realms" on:click={() => openScreen("multiplayer_realms")}/>
                    </MainButton>
                    <MainButton title={BRAND_NAME} icon="bramble" compact on:click={toggleButtons}/>
                    <MainButton title="Options" icon="options" compact on:click={() => openScreen("options")}/>
                </div>
            {:else if clientButtonsShown}
                <div class="main-buttons" in:fly={{duration: motionDuration, x: 16}}>
                    <MainButton title="Proxy Manager" icon="proxymanager" on:click={() => openScreen("proxymanager")}/>
                    <MainButton title="Click GUI" icon="clickgui" on:click={() => openScreen("clickgui")}/>
                    <!-- <MainButton title="Scripts" icon="scripts"/> -->
                    <MainButton title="Back" icon="back-large" on:click={toggleButtons}/>
                </div>
            {/if}
        </section>
    </div>

    <div class="footer" in:fly|global={{duration: motionDuration, y: 12}}>
        <ButtonContainer>
            <IconTextButton icon="icon-exit.svg" title="Exit" on:click={exitClient}/>
            <IconTextButton icon="icon-eye.svg" title="Basic Mode" on:click={toggleBasicMode}/>
            <IconButton icon="change-background" title="Toggle Shader" on:click={toggleBackgroundShaderEnabled}/>
        </ButtonContainer>
    </div>
</div>

<style lang="scss">
  .title-screen {
    position: relative;
    flex: 1;
    display: flex;
    flex-direction: column;
    row-gap: 28px;
    min-height: 0;
    container: title-screen / inline-size;
  }

  .menu-area {
    flex: 1;
    display: grid;
    align-items: center;
    min-height: 0;
  }

  .main-menu {
    height: 100%;
    max-height: 440px;
    overflow: hidden;
    background-color: var(--glass-large-color);
  }

  .main-buttons {
    display: grid;
    grid-auto-flow: column;
    grid-template-rows: repeat(2, minmax(0, 1fr));
    grid-template-columns: 5fr 5fr 3fr;
    height: 100%;
  }

  .footer {
    display: flex;
    flex-wrap: wrap;
    justify-content: space-between;
    gap: 12px;
  }

  @container title-screen (max-width: 800px) {
    .main-buttons {
      grid-auto-flow: row;
      grid-auto-rows: minmax(0, 1fr);
      grid-template-rows: none;
      grid-template-columns: minmax(0, 1fr);
    }
  }
</style>
