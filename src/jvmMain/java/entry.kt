import com.sedmelluq.discord.lavaplayer.player.AudioLoadResultHandler
import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager
import com.sedmelluq.discord.lavaplayer.player.DefaultAudioPlayerManager
import com.sedmelluq.discord.lavaplayer.player.event.TrackEndEvent
import com.sedmelluq.discord.lavaplayer.source.AudioSourceManagers
import com.sedmelluq.discord.lavaplayer.tools.FriendlyException
import com.sedmelluq.discord.lavaplayer.track.AudioPlaylist
import com.sedmelluq.discord.lavaplayer.track.AudioTrack
import dev.kord.common.annotation.KordVoice
import dev.kord.common.entity.Snowflake
import dev.kord.core.Kord
import dev.kord.core.behavior.channel.connect
import dev.kord.core.entity.channel.VoiceChannel
import dev.kord.core.event.gateway.ReadyEvent
import dev.kord.core.on
import dev.kord.voice.AudioFrame
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.selects.onTimeout
import kotlinx.coroutines.selects.select
import kotlin.time.Duration.Companion.milliseconds

const val CHANNEL = 480762048133857300

suspend fun main(vararg args: String) = coroutineScope {
//    Remove.test0()
//
//    return@coroutineScope

    System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "trace")
    println("connecting as ${args[0]}")
    val kord = Kord(args[0])
    kord.on<ReadyEvent> {
        println("connected.")

        entry_soundcloud(kord)
//        entry_mirror(kord)
    }
    kord.login()
}

@OptIn(KordVoice::class, ExperimentalCoroutinesApi::class)
suspend fun entry_mirror(kord: Kord) = coroutineScope {
    val channel = kord.getChannelOf<VoiceChannel>(Snowflake(CHANNEL)) ?: error("bad voice channel")

    val incoming = Channel<AudioFrame>()

    val connection = channel.connect {
        receiveVoice = true

        audioProvider {
            incoming.tryReceive().getOrNull()
//            select {
//                incoming.onReceive { it.also { println(it) } }
//                onTimeout(5.milliseconds) { null }
//            }
        }
    }

    launch {
        connection.streams.incomingAudioFrames.collect { incoming.send(it.second) }
    }
}

@OptIn(KordVoice::class)
suspend fun entry_soundcloud(kord: Kord) {
    val playerManager: AudioPlayerManager = DefaultAudioPlayerManager()
    AudioSourceManagers.registerRemoteSources(playerManager)
    val player = playerManager.createPlayer()

    playerManager.loadItem(
        "https://dn710001.ca.archive.org/0/items/boney-m-hit-collection-1996/09%20-%20Gotta%20Go%20Home.mp3",
        object : AudioLoadResultHandler {
            override fun trackLoaded(track: AudioTrack) {
                player.playTrack(track)

                player.addListener {
                    if (it is TrackEndEvent) player.playTrack(track.makeClone())
                }

                println("playing")
            }

            override fun playlistLoaded(playlist: AudioPlaylist?) {
                TODO("Not yet implemented")
            }

            override fun noMatches() {
                TODO("Not yet implemented")
            }

            override fun loadFailed(exception: FriendlyException?) {
                TODO("Not yet implemented")
            }

        })
    val channel = kord.getChannelOf<VoiceChannel>(Snowflake(CHANNEL)) ?: error("bad voice channel")
    channel.connect {
        audioProvider {
            player.provide().kord
        }
    }
}

private val com.sedmelluq.discord.lavaplayer.track.playback.AudioFrame?.kord: AudioFrame
    get() = this?.data?.let { AudioFrame(it) } ?: AudioFrame.SILENCE