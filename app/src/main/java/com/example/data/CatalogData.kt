package com.example.data

import com.example.model.Artist
import com.example.model.Playlist
import com.example.model.Song

object CatalogData {

    private val RAW_SONGS = listOf(
        Song(
            id = "song-1",
            title = "Naan Pizhai",
            artist = "Anirudh Ravichander",
            album = "Kaathuvaakula Rendu Kaadhal",
            duration = "3:42",
            durationSec = 222,
            language = "Tamil",
            genre = "romantic",
            artworkUrl = "https://c.saavncdn.com/403/Kaathuvaakula-Rendu-Kaadhal-Original-Motion-Picture-Soundtrack-Tamil-2022-20220428131043-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/403/33144d4e88c7886126eee32f6ed041e4_320.mp4",
            lyrics = listOf(
                "Naan pizhai neeyallo en dhisai...",
                "En kanavil vandhadhu pol neeyum nirkiraai...",
                "Kaatril aadum un koonthalin vaasam...",
                "Idhayam thudikkum idhalin osai...",
                "Uyire enakke en uyire...",
                "Un parvai ondre podhumadi kannae...",
                "Kaalam karaindhu pogum nodiyil...",
                "En ulagam unnil maarum..."
            )
        ),
        Song(
            id = "song-2",
            title = "Vaathi Coming",
            artist = "Anirudh Ravichander",
            album = "Master",
            duration = "4:14",
            durationSec = 254,
            language = "Tamil",
            genre = "party",
            artworkUrl = "https://c.saavncdn.com/347/Master-Tamil-2020-20200316084627-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/347/c536b256fca6b96aa432322c11c21fbb_320.mp4",
            lyrics = listOf(
                "Thalapathy entry... Kuthu tharu maaru...",
                "Vaathi coming othukko!",
                "Gana pattu theri kattu!",
                "Master ungal master vandharu!",
                "Dum duma dum kuthu beat!",
                "Vaathi raid... beat start aachu!",
                "Satham pottu aadu machi!"
            )
        ),
        Song(
            id = "song-3",
            title = "Gehra Hua (Dhurandhar)",
            artist = "Sachdev, Arijit Singh, Irshad Kamil",
            album = "Dhurandhar",
            duration = "4:56",
            durationSec = 296,
            language = "Hindi",
            genre = "trending",
            artworkUrl = "https://c.saavncdn.com/475/Dhurandhar-Hindi-2025-20260203083204-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/475/04cc3b6ccd915df473947d932f094545_320.mp4",
            lyrics = listOf(
                "Gehra hua yeh silsila...",
                "Teri meri baaton ka nasha...",
                "Raahon mein jab tu mil gaya...",
                "Dil se dil ka rasta khil gaya...",
                "Hum safar tu hi mera jahaan...",
                "Behta chala har ek pal yahan..."
            )
        ),
        Song(
            id = "song-4",
            title = "Rakita Rakita",
            artist = "Dhanush, Santhosh Narayanan",
            album = "Jagame Thandhiram",
            duration = "4:22",
            durationSec = 262,
            language = "Tamil",
            genre = "party",
            artworkUrl = "https://c.saavncdn.com/212/Jagame-Thandhiram-Original-Motion-Picture-Soundtrack--Tamil-2021-20210607095427-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/212/de52c587f02a1caad1c568f55c3e3c57_320.mp4",
            lyrics = listOf(
                "Rakita rakita rakita...",
                "Thara thappattai kuthu...",
                "En vazhi thani vazhiye!",
                "Suruttu koodi suthum velaiyil...",
                "Ethirigal kooda nanbar aavom!",
                "Kondaattam thaan namma vazhkai!"
            )
        ),
        Song(
            id = "song-5",
            title = "Jalabulajangu",
            artist = "Anirudh Ravichander",
            album = "Don",
            duration = "3:58",
            durationSec = 238,
            language = "Tamil",
            genre = "party",
            artworkUrl = "https://c.saavncdn.com/435/Don-Tamil-2022-20220512162818-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/435/8978e3a1d9c992345afce463e496db42_320.mp4",
            lyrics = listOf(
                "Jalabulajangu jalabulaja...",
                "Aatam pottu kootam koodu...",
                "College kalatta mudiyala pa...",
                "Jalabulajangu dance aadu!",
                "Namma batch mass batch!",
                "Party time full enjoyment!"
            )
        ),
        Song(
            id = "song-6",
            title = "Munbe Vaa",
            artist = "A.R. Rahman, Naresh Iyer, Shreya Ghoshal",
            album = "Sillunu Oru Kaadhal",
            duration = "5:32",
            durationSec = 332,
            language = "Tamil",
            genre = "romantic",
            artworkUrl = "https://c.saavncdn.com/106/Jillunu-Oru-Kadhal-2006-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/595/86c6a67ff7120d287cb4484ea020f488_320.mp4",
            lyrics = listOf(
                "Munbe vaa en anbe vaa...",
                "Oone vaa uyire vaa...",
                "Poo poovaai sindhum boomi...",
                "Nilave nilave sarigama paadavaa...",
                "Kaadhalenum peraruvi...",
                "Kannukkul paayuthey..."
            )
        ),
        Song(
            id = "song-7",
            title = "Kandha Sashti Kavasam",
            artist = "Mahanadhi Shobana",
            album = "Devotional Temple Hymns",
            duration = "6:15",
            durationSec = 375,
            language = "Tamil",
            genre = "devotional",
            artworkUrl = "https://c.saavncdn.com/142/Kandha-Sashti-Kavasam-Kandha-Guru-Kavasam-Tamil-2021-20211225201624-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/142/81cf203e50e5a475e7765c113b64ed8d_320.mp4",
            lyrics = listOf(
                "Thuthipporkku valvinai pom thunbam pom...",
                "Nenjil pathipporkku selvam palithuk kathithongum...",
                "Kandha vel mayil vel thunai...",
                "Sashtiyai nokka saravanabavanaar...",
                "Kadhirvel kavaca kaaval..."
            )
        ),
        Song(
            id = "song-8",
            title = "Chaleya",
            artist = "Arijit Singh, Shilpa Rao",
            album = "Jawan",
            duration = "3:20",
            durationSec = 200,
            language = "Hindi",
            genre = "trending",
            artworkUrl = "https://c.saavncdn.com/179/World-Music-Day-Best-Of-Bollywood-Hits-Hindi-2026-20260622111029-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/179/1be373323edc90024d93873d85f644ec_320.mp4",
            lyrics = listOf(
                "Ishq shava mushq shava...",
                "Teri aakhon ke jadoo chaleya...",
                "Chaleya teri ore chaleya...",
                "Tu hi mera sach tu hi dua...",
                "Man mast magan ho gaya..."
            )
        ),
        Song(
            id = "song-9",
            title = "Aalaporaan Thamizhan",
            artist = "A.R. Rahman, Kailash Kher, Sathya Prakash",
            album = "Mersal",
            duration = "5:48",
            durationSec = 348,
            language = "Tamil",
            genre = "trending",
            artworkUrl = "https://c.saavncdn.com/492/Mersal-Tamil-2017-20170820120559-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/492/eb45d961a1639b3c3a6df4c8777fa71c_320.mp4",
            lyrics = listOf(
                "Aalaporaan thamizhan ulagam muzhukka...",
                "Veera thamizhan singam pola varaan!",
                "Nila karuppu kodi parakkattum...",
                "Thamizh makkal vetri kodi..."
            )
        ),
        Song(
            id = "song-10",
            title = "Enna Solla Pogirai",
            artist = "Shankar Mahadevan",
            album = "Kandukondain Kandukondain",
            duration = "5:58",
            durationSec = 358,
            language = "Tamil",
            genre = "romantic",
            artworkUrl = "https://c.saavncdn.com/544/Kandukondain-Kandukondain-Tamil-2000-20220429143413-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/544/ab5c81da425ea99925022a7af05cbb71_320.mp4",
            lyrics = listOf(
                "Enna solla pogirai...",
                "Sandhana thendrale jannal vandhu theendutho...",
                "Mounamaai iruppadha enna solla pogirai...",
                "En aayul rekhai un viralil ulladhey..."
            )
        ),
        Song(
            id = "song-11",
            title = "Arabic Kuthu - Halamithi Habibo",
            artist = "Anirudh Ravichander, Jonita Gandhi",
            album = "Beast",
            duration = "4:39",
            durationSec = 279,
            language = "Tamil",
            genre = "party",
            artworkUrl = "https://c.saavncdn.com/510/Beast-Tamil-2022-20220504184736-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/510/9d96fc7ddd4ffadb745f25aed86f7a4e_320.mp4",
            lyrics = listOf(
                "Malama pitha pithadhe...",
                "Halamithi habibo habibo...",
                "Arabic kuthu beat beat!",
                "Dance baby dance!"
            )
        ),
        Song(
            id = "song-12",
            title = "Thiruppugazh Divine Chant",
            artist = "Nithyasree Mahadevan",
            album = "Murugan Devotional Classic",
            duration = "4:45",
            durationSec = 285,
            language = "Tamil",
            genre = "devotional",
            artworkUrl = "https://c.saavncdn.com/805/Marugelara-Telugu-2008-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/805/c7405840618f62ef742f5fbefc506ccd_320.mp4",
            lyrics = listOf(
                "Muthai tharu patthi thirunagai...",
                "Athikira shatthi charavana...",
                "Mutthu kumarane Murugane arul...",
                "Kandan thiruvadi saranam..."
            )
        ),
        Song(
            id = "song-13",
            title = "Hukum",
            artist = "Anirudh Ravichander",
            album = "Jailer",
            duration = "3:27",
            durationSec = 207,
            language = "Tamil",
            genre = "trending",
            artworkUrl = "https://c.saavncdn.com/435/Jailer-Telugu-2023-20230810132954-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/435/4161a58e6cff0010c02431e6c21728d9_320.mp4",
            lyrics = listOf(
                "Hukum... Tiger ka hukum!",
                "Alappara kelapparom!",
                "Thalaivar nirandharam!",
                "Superstar style unakku puriyaadhu!",
                "Ketta paiyan sir intha Kaali!"
            )
        ),
        Song(
            id = "song-14",
            title = "Badass",
            artist = "Anirudh Ravichander",
            album = "Leo",
            duration = "3:49",
            durationSec = 229,
            language = "Tamil",
            genre = "party",
            artworkUrl = "https://c.saavncdn.com/415/Leo-Original-Motion-Picture-Soundtrack-English-2023-20231019170311-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/415/46a7b21d2a3f4b9e019a7cdff7442c55_320.mp4",
            lyrics = listOf(
                "Badass Mr Leo das is a badass!",
                "Bloody sweet...",
                "Gun shot ready!",
                "Leo das is on fire!"
            )
        ),
        Song(
            id = "song-15",
            title = "Kaavaalaa",
            artist = "Anirudh Ravichander, Shilpa Rao",
            album = "Jailer",
            duration = "3:10",
            durationSec = 190,
            language = "Tamil",
            genre = "party",
            artworkUrl = "https://c.saavncdn.com/187/Jailer-Tamil-2023-20230728081443-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/187/49797372d021638077d8a6b749068bc8_320.mp4",
            lyrics = listOf(
                "Kaavaalaa nuvvu kaavaalaa...",
                "Heartu beat start aayindhi...",
                "Dance floor shake aavudhu!",
                "Tamannaah step super!"
            )
        ),
        Song(
            id = "song-16",
            title = "Rowdy Baby",
            artist = "Dhanush, Dhee, Yuvan Shankar Raja",
            album = "Maari 2",
            duration = "4:41",
            durationSec = 281,
            language = "Tamil",
            genre = "party",
            artworkUrl = "https://c.saavncdn.com/982/Yuvan-Forever-Tamil-2019-20190826104449-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/982/d3b97aff0fa3e67e76047c8f3fc32e70_320.mp4",
            lyrics = listOf(
                "Hey en rowdy baby...",
                "Nee en kootu kalavaani...",
                "Unna paatha aatam varudhu!",
                "Senjiduven senjiduven!"
            )
        ),
        Song(
            id = "song-17",
            title = "Dippam Dappam",
            artist = "Anirudh Ravichander, Anthony Daasan",
            album = "Kaathuvaakula Rendu Kaadhal",
            duration = "3:46",
            durationSec = 226,
            language = "Tamil",
            genre = "party",
            artworkUrl = "https://c.saavncdn.com/403/Kaathuvaakula-Rendu-Kaadhal-Original-Motion-Picture-Soundtrack-Tamil-2022-20220428131043-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/403/1a833ab353132dfe3d5f48ecd1c80334_320.mp4",
            lyrics = listOf(
                "Dippam dappam dippam dappam...",
                "Kanmani un kaadhal vendum...",
                "Khatija un azhagu vendum...",
                "Rendu kaadhal oru manadhil!"
            )
        ),
        Song(
            id = "song-18",
            title = "Megham Karukatha",
            artist = "Dhanush, Anirudh Ravichander",
            album = "Thiruchitrambalam",
            duration = "4:39",
            durationSec = 279,
            language = "Tamil",
            genre = "romantic",
            artworkUrl = "https://c.saavncdn.com/238/Thiruchitrambalam-Tamil-2022-20220927091058-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/238/1ceb75e4503fcc4d5110bb238a9b3ca4_320.mp4",
            lyrics = listOf(
                "Megham karukatha penne penne...",
                "Mazhai saaral vizhundhadhey...",
                "Un kooda nadakka aasa...",
                "Thanimayil un ninaive..."
            )
        ),
        Song(
            id = "song-19",
            title = "Jimikki Ponnu",
            artist = "Anirudh Ravichander, Jonita Gandhi",
            album = "Varisu",
            duration = "3:44",
            durationSec = 224,
            language = "Tamil",
            genre = "party",
            artworkUrl = "https://c.saavncdn.com/145/Varisu-Tamil-2022-20221226190213-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/145/b58fb16bcca4b777a5acb7a0a960a5d9_320.mp4",
            lyrics = listOf(
                "Jimikki ponnu jimikki ponnu...",
                "Azhagaana un kaadhu jimikki...",
                "Varisu thaan un manasukku...",
                "Aattam pottu kondaduvom!"
            )
        ),
        Song(
            id = "song-20",
            title = "Thenmozhi",
            artist = "Santhosh Narayanan, Anirudh Ravichander",
            album = "Thiruchitrambalam",
            duration = "4:12",
            durationSec = 252,
            language = "Tamil",
            genre = "romantic",
            artworkUrl = "https://c.saavncdn.com/238/Thiruchitrambalam-Tamil-2022-20220927091058-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/238/2711c742e89bb1c54121ab64ae2423e9_320.mp4",
            lyrics = listOf(
                "Thenmozhi poonkodi...",
                "Vaanavil kaattudhu un vizhi...",
                "En vaazhvil un anbu perumazhai...",
                "Endrum unnodae naan vaazhven..."
            )
        ),
        Song(
            id = "song-21",
            title = "Why This Kolaveri Di",
            artist = "Anirudh Ravichander, Dhanush",
            album = "3",
            duration = "4:23",
            durationSec = 263,
            language = "Tamil",
            genre = "trending",
            artworkUrl = "https://c.saavncdn.com/932/3-Hindi-2012-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/932/7cf7f8a9d9c3faa2633d1605e97ba4a5_320.mp4",
            lyrics = listOf(
                "Yo boys I am singing song...",
                "Soup song... Flop song...",
                "Why this kolaveri kolaveri kolaveri di...",
                "Distance-la moon-u moon-u...",
                "Moon-u color-u white-u...",
                "Night-u darkness-la light-u...",
                "Girl-u heart-u black-u..."
            )
        ),
        Song(
            id = "song-22",
            title = "Kaathalae Kaathalae",
            artist = "Govind Vasantha, Chinmayi",
            album = "96",
            duration = "3:13",
            durationSec = 193,
            language = "Tamil",
            genre = "romantic",
            artworkUrl = "https://c.saavncdn.com/398/We-Love-Chinmayi-Sripaada-Tamil-2018-20260519152146-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/398/df4209a97698f1f061e10b706baa95ab_320.mp4",
            lyrics = listOf(
                "Konjum pooraname...",
                "Kaathalae kaathalae ennai enna seiya pogirai...",
                "Un anbil naan vizhundhen...",
                "Kaatril parakkum nenjam..."
            )
        ),
        Song(
            id = "song-23",
            title = "Marana Mass",
            artist = "Anirudh Ravichander, S.P. Balasubrahmanyam",
            album = "Petta",
            duration = "3:36",
            durationSec = 216,
            language = "Tamil",
            genre = "party",
            artworkUrl = "https://c.saavncdn.com/497/Anirudh-Certified-Bangers-Tamil-2026-20261014185600-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/497/8c0d3e5a86ad4cd7bdcef898bb81062b_320.mp4",
            lyrics = listOf(
                "Kaali dharisanam kedaikuma...",
                "Marana mass thalaivar entry!",
                "Petta paraak!",
                "Aattam pottu tharikettu paadu!"
            )
        ),
        Song(
            id = "song-24",
            title = "Kutti Story",
            artist = "Vijay, Anirudh Ravichander",
            album = "Master",
            duration = "5:02",
            durationSec = 302,
            language = "Tamil",
            genre = "party",
            artworkUrl = "https://c.saavncdn.com/347/Master-Tamil-2020-20200316084627-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/347/a9a507593fa9b9d0f1b448d0fb8c4f07_320.mp4",
            lyrics = listOf(
                "Let me sing a kutti story...",
                "Pay attention listen to me...",
                "Life is very short nanba...",
                "Always be happy!"
            )
        ),
        Song(
            id = "song-25",
            title = "Enjoy Enjaami",
            artist = "Dhee, Arivu, Santhosh Narayanan",
            album = "Enjoy Enjaami",
            duration = "4:39",
            durationSec = 279,
            language = "Tamil",
            genre = "party",
            artworkUrl = "https://c.saavncdn.com/940/Enjoy-Enjaami-Tamil-2021-20260227060111-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/940/d9265bc9d27d51d4296ef27de2547ba0_320.mp4",
            lyrics = listOf(
                "Cuckoo cuckoo thangachi cuckoo...",
                "Enjoy enjaami vaango vaango...",
                "Nalla padiyaaga paadum boomi..."
            )
        ),
        Song(
            id = "song-26",
            title = "Thalli Pogathey",
            artist = "Sid Sriram, A.R. Rahman",
            album = "Achcham Yenbadhu Madamaiyada",
            duration = "4:27",
            durationSec = 267,
            language = "Tamil",
            genre = "romantic",
            artworkUrl = "https://c.saavncdn.com/078/Achcham-Yenbadhu-Madamaiyada-A-Tamil-2016-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/078/e41befef292f19b4fd8452e25915077e_320.mp4",
            lyrics = listOf(
                "Thalli pogathey enaiyum thalli pogathey...",
                "Un nizhal thoda vizhaikkiren...",
                "Iravil un kural ketka thavikkiren..."
            )
        ),
        Song(
            id = "song-27",
            title = "Selfie Pulla",
            artist = "Vijay, Sunidhi Chauhan, Anirudh Ravichander",
            album = "Kaththi",
            duration = "4:51",
            durationSec = 291,
            language = "Tamil",
            genre = "party",
            artworkUrl = "https://c.saavncdn.com/689/Kaththi-Tamil-2025-20250930143442-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/689/cda8cf8f016901f5fd85f855e3543865_320.mp4",
            lyrics = listOf(
                "Let's take a selfie pulla...",
                "Give me a umma pulla...",
                "Facebook-il upload panna ready!"
            )
        ),
        Song(
            id = "song-28",
            title = "Mental Manadhil",
            artist = "A.R. Rahman, Jonita Gandhi",
            album = "O Kadhal Kanmani",
            duration = "3:30",
            durationSec = 210,
            language = "Tamil",
            genre = "party",
            artworkUrl = "https://c.saavncdn.com/196/The-Love-Diaries-of-Rahman-Harris-Tamil-2026-20260612153757-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/196/d9f09106f38c4a1e3715cb104a4e2eec_320.mp4",
            lyrics = listOf(
                "Mental manadhil mental manadhil...",
                "Laka laka laka beat beat!",
                "Kaadhal panithuli vizhundhadhu!"
            )
        ),
        Song(
            id = "song-29",
            title = "Kannazhaga (The Kiss of Love)",
            artist = "Dhanush, Shruti Haasan, Anirudh Ravichander",
            album = "3",
            duration = "3:25",
            durationSec = 205,
            language = "Tamil",
            genre = "romantic",
            artworkUrl = "https://c.saavncdn.com/195/3-Tamil-2011-20210522203119-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/195/2c5188170076261cd37abdad8ff0caa2_320.mp4",
            lyrics = listOf(
                "Kannazhaga kaalazhaga...",
                "Ponnazhaga pennazhaga...",
                "Engeyo kaetta kural pola un kural..."
            )
        ),
        Song(
            id = "song-30",
            title = "Kanave Kanave",
            artist = "Anirudh Ravichander",
            album = "David",
            duration = "4:46",
            durationSec = 286,
            language = "Tamil",
            genre = "romantic",
            artworkUrl = "https://c.saavncdn.com/470/David-2012-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/470/763cdd1fafbf1c17a5996ec8ff1e5c0a_320.mp4",
            lyrics = listOf(
                "Kanave kanave kalaiyadhey...",
                "Un vizhiyil en ninaivu...",
                "Idhayam thudikkum idathil un per..."
            )
        ),
        Song(
            id = "song-31",
            title = "Pookkalae Sattru Oyivedungal",
            artist = "A.R. Rahman, Haricharan, Shreya Ghoshal",
            album = "I",
            duration = "5:08",
            durationSec = 308,
            language = "Tamil",
            genre = "romantic",
            artworkUrl = "https://c.saavncdn.com/590/I-Tamil-2014-20190822153052-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/590/dc9e41c1e0659a2071ff5eb933524648_320.mp4",
            lyrics = listOf(
                "Pookkalae sattru oyivedungal...",
                "Aval vandhuvittaal...",
                "Azhagil ungalai minji ninraal..."
            )
        ),
        Song(
            id = "song-32",
            title = "Neeyum Naanum Anbe",
            artist = "Hiphop Tamizha, Raghu Dixit",
            album = "Imaikkaa Nodigal",
            duration = "4:45",
            durationSec = 285,
            language = "Tamil",
            genre = "romantic",
            artworkUrl = "https://c.saavncdn.com/015/Imaikkaa-Nodigal-Original-Motion-Picture-Soundtrack-Tamil-2018-20251026054442-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/015/1071c160f1c11471287b4015f5dedf62_320.mp4",
            lyrics = listOf(
                "Neeyum naanum anbe...",
                "Sollum varthaigal unnaal maari pogudhey...",
                "Kannaadi paarka thonudhey..."
            )
        ),
        Song(
            id = "song-33",
            title = "Orasaadha",
            artist = "Vivek - Mervin, Ku Karthik",
            album = "7UP Madras Gig",
            duration = "3:55",
            durationSec = 235,
            language = "Tamil",
            genre = "romantic",
            artworkUrl = "https://c.saavncdn.com/868/This-is-Kaadhal-3-Tamil-2026-20260206191032-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/868/47fa82666c29b04f1fe135cc747bb9f8_320.mp4",
            lyrics = listOf(
                "Orasaadha ussuravula...",
                "Nee siricha pothumadi...",
                "Kooda vantha pothumadi..."
            )
        ),
        Song(
            id = "song-34",
            title = "Uyire Enn Uyire",
            artist = "Bombay Jayashri, Karthik, Anuradha Sriram",
            album = "Thotti Jaya",
            duration = "5:33",
            durationSec = 333,
            language = "Tamil",
            genre = "romantic",
            artworkUrl = "https://c.saavncdn.com/005/Thotti-Jaya-Tamil-2005-20220706004607-500x500.jpg",
            streamUrl = "https://aac.saavncdn.com/005/6c71bd6dad3028b176ae534980f91208_320.mp4",
            lyrics = listOf(
                "Uyire enn uyire...",
                "Ennai vittu pogathey...",
                "Un moochin kaatril naan vaazhven..."
            )
        )
    )

    // (year, addedTimestamp, playCount)
    private val SONG_METADATA = mapOf(
        "song-16" to Triple("2019", 1566800000000L, 1520000000L), // Rowdy Baby (1.52B plays)
        "song-11" to Triple("2022", 1651600000000L, 530000000L),  // Arabic Kuthu (530M plays)
        "song-25" to Triple("2021", 1615100000000L, 510000000L),  // Enjoy Enjaami (510M plays)
        "song-21" to Triple("2012", 1321400000000L, 480000000L),  // Why This Kolaveri Di (480M plays)
        "song-2"  to Triple("2021", 1610000000000L, 460000000L),  // Vaathi Coming (460M plays)
        "song-8"  to Triple("2023", 1690000000000L, 420000000L),  // Chaleya (420M plays)
        "song-13" to Triple("2023", 1691600000000L, 390000000L),  // Hukum (390M plays)
        "song-15" to Triple("2023", 1690500000000L, 360000000L),  // Kaavaalaa (360M plays)
        "song-23" to Triple("2019", 1546200000000L, 320000000L),  // Marana Mass (320M plays)
        "song-6"  to Triple("2006", 1146400000000L, 320000000L),  // Munbe Vaa (320M plays)
        "song-9"  to Triple("2017", 1503200000000L, 290000000L),  // Aalaporaan Thamizhan (290M plays)
        "song-27" to Triple("2014", 1411500000000L, 290000000L),  // Selfie Pulla (290M plays)
        "song-24" to Triple("2020", 1581600000000L, 280000000L),  // Kutti Story (280M plays)
        "song-14" to Triple("2023", 1697700000000L, 270000000L),  // Badass (270M plays)
        "song-26" to Triple("2016", 1452900000000L, 265000000L),  // Thalli Pogathey (265M plays)
        "song-33" to Triple("2018", 1528700000000L, 255000000L),  // Orasaadha (255M plays)
        "song-31" to Triple("2014", 1410700000000L, 245000000L),  // Pookkalae Sattru Oyivedungal (245M plays)
        "song-18" to Triple("2022", 1664200000000L, 230000000L),  // Megham Karukatha (230M plays)
        "song-29" to Triple("2011", 1324600000000L, 225000000L),  // Kannazhaga (225M plays)
        "song-19" to Triple("2023", 1672000000000L, 220000000L),  // Jimikki Ponnu (220M plays)
        "song-1"  to Triple("2022", 1651100000000L, 215000000L),  // Naan Pizhai (215M plays)
        "song-32" to Triple("2018", 1530000000000L, 210000000L),  // Neeyum Naanum Anbe (210M plays)
        "song-22" to Triple("2018", 1535100000000L, 195000000L),  // Kaathalae Kaathalae (195M plays)
        "song-17" to Triple("2022", 1651100000000L, 195000000L),  // Dippam Dappam (195M plays)
        "song-4"  to Triple("2021", 1623000000000L, 190000000L),  // Rakita Rakita (190M plays)
        "song-30" to Triple("2012", 1357000000000L, 185000000L),  // Kanave Kanave (185M plays)
        "song-5"  to Triple("2022", 1652300000000L, 180000000L),  // Jalabulajangu (180M plays)
        "song-28" to Triple("2015", 1426400000000L, 175000000L),  // Mental Manadhil (175M plays)
        "song-20" to Triple("2022", 1664200000000L, 170000000L),  // Thenmozhi (170M plays)
        "song-34" to Triple("2005", 1126100000000L, 165000000L),  // Uyire Enn Uyire (165M plays)
        "song-10" to Triple("2000", 956900000000L,  140000000L),  // Enna Solla Pogirai (140M plays)
        "song-3"  to Triple("2026", 1738500000000L, 110000000L),  // Gehra Hua (110M plays)
        "song-7"  to Triple("2021", 1640000000000L,  85000000L),  // Kandha Sashti Kavasam (85M plays)
        "song-12" to Triple("2008", 1200000000000L,  75000000L)   // Thiruppugazh (75M plays)
    )

    val SONGS: List<Song> = RAW_SONGS.map { song ->
        val meta = SONG_METADATA[song.id]
        if (meta != null) {
            song.copy(
                year = meta.first,
                addedTimestamp = meta.second,
                playCount = meta.third
            )
        } else song
    }

    val ARTISTS = listOf(
        Artist(
            id = "artist-1",
            name = "Anirudh",
            full = "Anirudh Ravichander",
            image = "https://c.saavncdn.com/artists/Anirudh_Ravichander_003_20260121134149_500x500.jpg",
            followers = "14.2M",
            monthlyListeners = "24.5M"
        ),
        Artist(
            id = "artist-2",
            name = "A.R. Rahman",
            full = "A.R. Rahman",
            image = "https://c.saavncdn.com/artists/AR_Rahman_002_20210120084455_500x500.jpg",
            followers = "22.8M",
            monthlyListeners = "32.1M"
        ),
        Artist(
            id = "artist-3",
            name = "Yuvan",
            full = "Yuvan Shankar Raja",
            image = "https://c.saavncdn.com/artists/Yuvan_Shankar_Raja_002_20180802174245_500x500.jpg",
            followers = "9.5M",
            monthlyListeners = "15.3M"
        ),
        Artist(
            id = "artist-4",
            name = "Sid Sriram",
            full = "Sid Sriram",
            image = "https://c.saavncdn.com/artists/Sid_Sriram_005_20240425180600_500x500.jpg",
            followers = "8.1M",
            monthlyListeners = "12.8M"
        ),
        Artist(
            id = "artist-5",
            name = "Jonita",
            full = "Jonita Gandhi",
            image = "https://c.saavncdn.com/artists/Jonita_Gandhi_003_20180507091741_500x500.jpg",
            followers = "5.4M",
            monthlyListeners = "9.6M"
        ),
        Artist(
            id = "artist-6",
            name = "Shreya Ghoshal",
            full = "Shreya Ghoshal",
            image = "https://c.saavncdn.com/artists/Shreya_Ghoshal_007_20241101074144_500x500.jpg",
            followers = "18.3M",
            monthlyListeners = "28.9M"
        ),
        Artist(
            id = "artist-7",
            name = "Santhosh Narayanan",
            full = "Santhosh Narayanan",
            image = "https://c.saavncdn.com/artists/Santhosh_Narayanan_002_20250527101718_500x500.jpg",
            followers = "7.2M",
            monthlyListeners = "11.4M"
        ),
        Artist(
            id = "artist-8",
            name = "Arijit Singh",
            full = "Arijit Singh",
            image = "https://c.saavncdn.com/artists/Arijit_Singh_004_20241118063717_500x500.jpg",
            followers = "38.5M",
            monthlyListeners = "45.2M"
        ),
        Artist(
            id = "artist-9",
            name = "Dhanush",
            full = "Dhanush",
            image = "https://c.saavncdn.com/artists/Dhanush_500x500.jpg",
            followers = "12.1M",
            monthlyListeners = "16.8M"
        )
    )

    val INITIAL_PLAYLISTS: List<Playlist> = emptyList()

    /**
     * Maps artist name to verified authentic CDN portrait with fuzzy/alias support.
     */
    fun resolveArtistImage(artistName: String, defaultImage: String = ""): String {
        val clean = artistName.lowercase().replace(".", " ").replace("-", " ").trim()
        val match = ARTISTS.find {
            val aClean = it.name.lowercase().replace(".", " ")
            val fClean = it.full.lowercase().replace(".", " ")
            clean.contains(aClean) || clean.contains(fClean) || aClean.contains(clean) || fClean.contains(clean)
        }
        return match?.image ?: defaultImage.ifBlank {
            "https://c.saavncdn.com/artists/Anirudh_Ravichander_003_20260121134149_500x500.jpg"
        }
    }
}
