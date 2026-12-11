package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

data class Channel(
    val id: String,
    val name: String,
    val logoUrl: String,
    val streamUrl: String,
    val category: String,
    val language: String,
    val description: String = "Live Live stream broadcast"
)

object ChannelProvider {
    val categories = listOf(
        "All",
        "News",
        "Sport",
        "Movies",
        "Entertainment",
        "Kids",
        "Documentary",
        "Religious",
        "Music"
    )

    val channelsList = listOf(
        Channel(
            id = "rudaw_tv",
            name = "RUDAW TV",
            logoUrl = "https://docdog.top/logo/countries/kurdistan/RUDAWTV.jpg",
            streamUrl = "http://31.43.191.125:8080/restream/restream/25207",
            category = "News",
            language = "Kurdish",
            description = "RUDAW TV live broadcast."
        ),
        Channel(
            id = "kurdistan_24",
            name = "KURDISTAN 24",
            logoUrl = "https://docdog.top/logo/countries/kurdistan/kurdistan24.png",
            streamUrl = "http://31.43.191.125:8080/restream/restream/25192",
            category = "News",
            language = "Kurdish",
            description = "KURDISTAN 24 live broadcast."
        ),
        Channel(
            id = "ava_media",
            name = "AVA Media",
            logoUrl = "https://github.com/user-attachments/assets/a9259f18-b9f2-4aa0-86f0-8fba1f343e69",
            streamUrl = "http://hlspackager.akamaized.net/live/DB/AVA_TV/HLS/AVA_TV-avc1_2500000=10002,mp4a_128000=20000.m3u8",
            category = "News",
            language = "Kurdish",
            description = "AVA Media live broadcast."
        ),
        Channel(
            id = "channel_8",
            name = "Channel 8",
            logoUrl = "https://i.ibb.co/BHQnK3YC/20261210-054334.png",
            streamUrl = "https://live.channel8.com/Channel8-Kurdish/index.fmp4.m3u8",
            category = "News",
            language = "Kurdish",
            description = "Channel 8 live broadcast."
        ),
        Channel(
            id = "kurdistan_tv",
            name = "Kurdistan TV",
            logoUrl = "https://i.imgur.com/mjQptpc.png",
            streamUrl = "http://31.43.191.125:8080/restream/restream/130388",
            category = "News",
            language = "Kurdish",
            description = "Kurdistan TV live broadcast."
        ),
        Channel(
            id = "kurdsat_news",
            name = "Kurdsat News",
            logoUrl = "https://i.imgur.com/F3XRwkt.png",
            streamUrl = "https://hlspackager.akamaized.net/live/DB/KURDSAT_NEWS/HLS/KURDSAT_NEWS.m3u8",
            category = "News",
            language = "Kurdish",
            description = "Kurdsat News live broadcast."
        ),
        Channel(
            id = "nrt_tv",
            name = "NRT TV",
            logoUrl = "https://i.imgur.com/uGKGtbW.png",
            streamUrl = "http://31.43.191.125:8080/restream/restream/25203",
            category = "News",
            language = "Kurdish",
            description = "NRT TV live broadcast."
        ),
        Channel(
            id = "zagros_tv",
            name = "Zagros TV",
            logoUrl = "https://i.imgur.com/9Mspf32.png",
            streamUrl = "https://hlspackager.akamaized.net/live/DB/ZAGROS_TV/HLS/ZAGROS_TV.m3u8",
            category = "News",
            language = "Kurdish",
            description = "Zagros TV live broadcast."
        ),
        Channel(
            id = "al_iraqia_kurdish",
            name = "Al Iraqia Kurdish",
            logoUrl = "https://gateway.esite-lab.com/file-storage/api/v1/public/uploads/2025/3/8/7a8a2548d8e5850e87066d2e573796189.png",
            streamUrl = "https://imn-live.esite-lab.com/hls/iraqia-kurdish.m3u8",
            category = "News",
            language = "Kurdish",
            description = "Al Iraqia Kurdish live broadcast."
        ),
        Channel(
            id = "al_iraqia_news",
            name = "Al Iraqia News",
            logoUrl = "https://i.imgur.com/feQTXeZ.jpg",
            streamUrl = "https://imn-live.esite-lab.com/hls/iraqia-news.m3u8",
            category = "News",
            language = "Arabic",
            description = "Al Iraqia News live broadcast."
        ),
        Channel(
            id = "al_sharqiya_news",
            name = "Al Sharqiya News",
            logoUrl = "https://i.imgur.com/PeAcXB9.png",
            streamUrl = "https://indexforce.com/newshighres/mystream/playlist.m3u8",
            category = "News",
            language = "Arabic",
            description = "Al Sharqiya News live broadcast."
        ),
        Channel(
            id = "al_hadath",
            name = "Al Hadath",
            logoUrl = "https://i.imgur.com/De4SEWE.png",
            streamUrl = "https://av.alarabiya.net/alarabiapublish/alhadath.smil/playlist.m3u8",
            category = "News",
            language = "Arabic",
            description = "Al Hadath live broadcast."
        ),
        Channel(
            id = "asharq_news",
            name = "Asharq News",
            logoUrl = "https://i.imgur.com/bqRC3sl.png",
            streamUrl = "https://live-news.asharq.com/asharq.m3u8",
            category = "News",
            language = "Arabic",
            description = "Asharq News live broadcast."
        ),
        Channel(
            id = "trt_kurdi",
            name = "TRT Kurdi",
            logoUrl = "https://i.ibb.co/rKDS2jr4/20261210-061252.png",
            streamUrl = "https://tv-trtkurdi.medya.trt.com.tr/master.m3u8",
            category = "News",
            language = "Kurdish",
            description = "TRT Kurdi live broadcast."
        ),
        Channel(
            id = "alarabiya",
            name = "Alarabiya",
            logoUrl = "https://i.imgur.com/NXFkYFj.png",
            streamUrl = "https://live.alarabiya.net/alarabiapublish/alarabiya.smil/alarabiapublish/alarabiya_1080p/chunks.m3u8",
            category = "News",
            language = "Arabic",
            description = "Alarabiya live broadcast."
        ),
        Channel(
            id = "sky_news_arabia",
            name = "Sky News Arabia",
            logoUrl = "https://i.imgur.com/SvjU4h6.png",
            streamUrl = "https://live-stream.skynewsarabia.com/c-horizontal-channel/horizontal-stream/index.m3u8",
            category = "News",
            language = "Arabic",
            description = "Sky News Arabia live broadcast."
        ),
        Channel(
            id = "bbc_arabic",
            name = "BBC Arabic",
            logoUrl = "https://i.imgur.com/ScyTG6P.png",
            streamUrl = "https://vs-hls-pushb-ww-live.akamaized.net/x=4/i=urn:bbc:pips:service:bbc_arabic_tv/pc_hd_abr_v2.m3u8",
            category = "News",
            language = "Arabic",
            description = "BBC Arabic live broadcast."
        ),
        Channel(
            id = "bbc_news",
            name = "BBC News",
            logoUrl = "https://xstreamcp-assets-msp.streamready.in/assets/LIVETV/LIVECHANNEL/LIVETV_LIVETVCHANNEL_BBC_NEWS/images/LOGO_HD/image.png",
            streamUrl = "https://dash2.antik.sk/live/test_bbc_world/playlist.m3u8",
            category = "News",
            language = "English",
            description = "BBC News live broadcast."
        ),
        Channel(
            id = "nrt_sport",
            name = "NRT Sport",
            logoUrl = "https://mixmedia.tv/wp-content/uploads/2022/08/nrt-sport.png",
            streamUrl = "http://185.95.184.26:25461/11787/2486/167?token=GkRZU0dfQAsUUFRWBQsEUgMMUFEBAAFSDAAFClVQXQdZUwcFAQNRUA5BSURETRRSA1VqWVwbCwICDh4bQUUARz4PVRAOFVYBFE9HEl5UAxVYCQIJDgEFBwEAAxUWRgxRQ1wTBwUAVQgUT0cDT00DRQxZWW9cXEdaV1wQA1pDCVlNRF5ca1MHXFcNAUQNG1YVThpcQ0gbC11BVV4VFlQMQRMHRVcWDUAAAVVTRBsbBVgXVkFCQRsLEX1oEBUWUx1BBAhCW1tZQAsUFxZEGxsPRD1KUENMS1RSWVxAGw4UVRdNRFxTTGgBXlgNAAVDUAlZERoPEgoMAREYG19WWl8RWhM5QVtQFVgTBVJUUAQbGw==",
            category = "Sport",
            language = "Kurdish",
            description = "NRT Sport live broadcast."
        ),
        Channel(
            id = "al_iraqia_sport",
            name = "Al Iraqia Sport",
            logoUrl = "https://i.imgur.com/DrrlxTO.png",
            streamUrl = "https://imn-live.esite-lab.com/hls/iraqia-sports-1.m3u8",
            category = "Sport",
            language = "International",
            description = "Al Iraqia Sport live broadcast."
        ),
        Channel(
            id = "ava_sport",
            name = "AVA Sport",
            logoUrl = "https://i.ibb.co/WW1dncB2/20261114-212125.png",
            streamUrl = "http://185.95.184.26:25461/11787/2486/4690?token=GkRZU0dfQAsUBQFVBAFTUQBaBQAIWFRVA1wECQBTXAECAwJUUVIBCA9BSURETRRSA1VqWVwbCwcCAAIVFkMWUBM5WFYWDUAFBkFJRENQC1JAAgQHAQ8JBwANAwsYFBVcBUQLEAEGVQEDQUlEUkESUhBWVFxnXVRFXVpXGw5YEFkNShNdWmgGVFsCCwIVA0QHQBQXWUtJEwlaTF5VGBQHXBUUUEZRFVgTB1dcXxUVRFQNTVtESkATCRZwYxsYFABNFQNfQV1YDBMMQREVFRVEXhFnR1VLTUNWVVRXSxYMRwVDShNfVU89UlkNCwNUTQ9YDEsXChoLBAMWFRBUW1gMQQ4UbkJdU0ALFFBUUwYLREo",
            category = "Sport",
            language = "Kurdish",
            description = "AVA Sport live broadcast."
        ),
        Channel(
            id = "bein_sports_1",
            name = "BEIN SPORTS 1",
            logoUrl = "https://docdog.top/logo/countries/bein/beinsports1.png",
            streamUrl = "http://31.43.191.125:8080/restream/restream/841",
            category = "Sport",
            language = "International",
            description = "BEIN SPORTS 1 live broadcast."
        ),
        Channel(
            id = "bein_sports_2",
            name = "BEIN SPORTS 2",
            logoUrl = "https://docdog.top/logo/countries/bein/beinsports2.png",
            streamUrl = "http://31.43.191.125:8080/restream/restream/842",
            category = "Sport",
            language = "International",
            description = "BEIN SPORTS 2 live broadcast."
        ),
        Channel(
            id = "bein_sports_3",
            name = "BEIN SPORTS 3",
            logoUrl = "https://docdog.top/logo/countries/bein/beinsports3.png",
            streamUrl = "http://31.43.191.125:8080/restream/restream/843",
            category = "Sport",
            language = "International",
            description = "BEIN SPORTS 3 live broadcast."
        ),
        Channel(
            id = "bein_sports_4",
            name = "BEIN SPORTS 4",
            logoUrl = "https://docdog.top/logo/countries/bein/beinsports4.png",
            streamUrl = "http://31.43.191.125:8080/restream/restream/844",
            category = "Sport",
            language = "International",
            description = "BEIN SPORTS 4 live broadcast."
        ),
        Channel(
            id = "farmodatv",
            name = "FarmodaTV",
            logoUrl = "https://i.imgur.com/x4KCQlH.png",
            streamUrl = "https://avr.host247.net/live/FarmodaTV/playlist.m3u8",
            category = "Religious",
            language = "Kurdish",
            description = "FarmodaTV live broadcast."
        ),
        Channel(
            id = "emantv",
            name = "EmanTv",
            logoUrl = "https://i.imgur.com/QmgaPSi.png",
            streamUrl = "https://avr.host247.net/live/emantv/playlist.m3u8",
            category = "Religious",
            language = "Kurdish",
            description = "EmanTv live broadcast."
        ),
        Channel(
            id = "amozhgary_tv",
            name = "Amozhgary TV",
            logoUrl = "https://i.imgur.com/sseqFsO.png",
            streamUrl = "https://app-live.org/live/3268334b/index.m3u8",
            category = "Religious",
            language = "Kurdish",
            description = "Amozhgary TV live broadcast."
        ),
        Channel(
            id = "kurdsat",
            name = "Kurdsat",
            logoUrl = "https://i.imgur.com/UAbSwYA.png",
            streamUrl = "https://hlspackager.akamaized.net/live/DB/KURDSAT_HD/HLS/KURDSAT_HD.m3u8",
            category = "Entertainment",
            language = "Kurdish",
            description = "Kurdsat live broadcast."
        ),
        Channel(
            id = "payam_tv",
            name = "Payam TV",
            logoUrl = "https://i.imgur.com/qySEibb.png",
            streamUrl = "https://hlspackager.akamaized.net/live/DB/PAYAM_TV/HLS/PAYAM_TV.m3u8",
            category = "Entertainment",
            language = "Kurdish",
            description = "Payam TV live broadcast."
        ),
        Channel(
            id = "waar_tv",
            name = "Waar TV",
            logoUrl = "https://i.imgur.com/rK0y02d.png",
            streamUrl = "https://live.kwikmotion.com/waarmedialive/waarmedia.smil/waarmediapublish/waarmedia_source/chunks.m3u8",
            category = "Entertainment",
            language = "Kurdish",
            description = "Waar TV live broadcast."
        ),
        Channel(
            id = "avar_tv",
            name = "Avar TV",
            logoUrl = "https://i.imgur.com/JazFBkW.jpeg",
            streamUrl = "https://avr.host247.net/live/AvarTv/playlist.m3u8",
            category = "Entertainment",
            language = "Kurdish",
            description = "Avar TV live broadcast."
        ),
        Channel(
            id = "al_iraqia",
            name = "Al Iraqia",
            logoUrl = "https://i.imgur.com/8qQouTW.jpg",
            streamUrl = "https://imn-live.esite-lab.com/hls/iraqia-general.m3u8",
            category = "Entertainment",
            language = "Arabic",
            description = "Al Iraqia live broadcast."
        ),
        Channel(
            id = "kanal_d",
            name = "Kanal D",
            logoUrl = "https://i.imgur.com/9o1atM6.png",
            streamUrl = "https://demiroren.daioncdn.net/kanald/kanald.m3u8?app=kanald_web&ce=3",
            category = "Entertainment",
            language = "International",
            description = "Kanal D live broadcast."
        ),
        Channel(
            id = "kanal_d_drama",
            name = "Kanal D Drama",
            logoUrl = "https://i.imgur.com/WIeZMKT.png",
            streamUrl = "https://cdn-uw2-prod.tsv2.amagi.tv/linear/amg01602-themahqfrance-vivekanald-samsungspain/playlist.m3u8",
            category = "Entertainment",
            language = "International",
            description = "Kanal D Drama live broadcast."
        ),
        Channel(
            id = "show_tv",
            name = "Show TV",
            logoUrl = "https://i.imgur.com/1l7SCCu.png",
            streamUrl = "https://rmtftbjlne.turknet.ercdn.net/bpeytmnqyp/showtv/showtv_1080p.m3u8",
            category = "Entertainment",
            language = "International",
            description = "Show TV live broadcast."
        ),
        Channel(
            id = "show_turk",
            name = "Show Turk",
            logoUrl = "https://i.imgur.com/fdZpGDj.png",
            streamUrl = "https://rmtftbjlne.turknet.ercdn.net/bpeytmnqyp/showturk/showturk.m3u8",
            category = "Entertainment",
            language = "International",
            description = "Show Turk live broadcast."
        ),
        Channel(
            id = "mixkurdy",
            name = "Mixkurdy",
            logoUrl = "https://i.imgur.com/WHeH5i7.png",
            streamUrl = "https://avr.host247.net/live/Mix-kurdy/playlist.m3u8",
            category = "Music",
            language = "Kurdish",
            description = "Mixkurdy live broadcast."
        ),
        Channel(
            id = "afarin_tv",
            name = "Afarin TV",
            logoUrl = "https://i.imgur.com/6MnXD7g.png",
            streamUrl = "https://65f16f0fdfc51.streamlock.net/afarinTV/livestream/playlist.m3u8",
            category = "Kids",
            language = "Kurdish",
            description = "Afarin TV live broadcast."
        ),
        Channel(
            id = "afarin_baxcha",
            name = "Afarin Baxcha",
            logoUrl = "https://i.ibb.co/pBQQx9Yd/20261210-061458.png",
            streamUrl = "https://5dcabf026b188.streamlock.net/afarinTV/livestream/playlist.m3u8",
            category = "Kids",
            language = "Kurdish",
            description = "Afarin Baxcha live broadcast."
        ),
        Channel(
            id = "zarok_tv",
            name = "Zarok TV",
            logoUrl = "https://i.imgur.com/o0eevnb.png",
            streamUrl = "https://zindikurmanci.zaroktv.com.tr/hls/stream.m3u8",
            category = "Kids",
            language = "Kurdish",
            description = "Zarok TV live broadcast."
        ),
        Channel(
            id = "minika_cocuk",
            name = "Minika Cocuk",
            logoUrl = "https://i.imgur.com/VCywMTv.png",
            streamUrl = "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/minikago_cocuk/minikago_cocuk.m3u8",
            category = "Kids",
            language = "International",
            description = "Minika Cocuk live broadcast."
        ),
        Channel(
            id = "minika_go",
            name = "Minika Go",
            logoUrl = "https://i.imgur.com/qIoipDq.png",
            streamUrl = "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/minikago/minikago.m3u8",
            category = "Kids",
            language = "International",
            description = "Minika Go live broadcast."
        ),
        Channel(
            id = "spacetoon",
            name = "Spacetoon",
            logoUrl = "https://upload.wikimedia.org/wikipedia/en/2/2b/Spacetoon_logo.png",
            streamUrl = "https://live-uae-next.spacetoongo.com/ST_MENA_NEXT/hls/r9p2hjipmw2kl.m3u8",
            category = "Kids",
            language = "Arabic",
            description = "Spacetoon live broadcast."
        )
    )
}

@Entity(tableName = "favorite_channels")
data class FavoriteChannel(
    @PrimaryKey val channelId: String,
    val bookmarkedAt: Long = System.currentTimeMillis()
)

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorite_channels ORDER BY bookmarkedAt DESC")
    fun getAllFavorites(): Flow<List<FavoriteChannel>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteChannel)

    @Delete
    suspend fun deleteFavorite(favorite: FavoriteChannel)

    @Query("DELETE FROM favorite_channels WHERE channelId = :id")
    suspend fun deleteFavoriteById(id: String)

    @Query("SELECT EXISTS(SELECT * FROM favorite_channels WHERE channelId = :id)")
    suspend fun isFavoriteState(id: String): Boolean
}

@Database(entities = [FavoriteChannel::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "liatv_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class FavoriteRepository(private val favoriteDao: FavoriteDao) {
    val allFavorites: Flow<List<FavoriteChannel>> = favoriteDao.getAllFavorites()

    suspend fun addFavorite(channelId: String) {
        favoriteDao.insertFavorite(FavoriteChannel(channelId))
    }

    suspend fun removeFavorite(channelId: String) {
        favoriteDao.deleteFavoriteById(channelId)
    }

    suspend fun isFavorite(channelId: String): Boolean {
        return favoriteDao.isFavoriteState(channelId)
    }
}
