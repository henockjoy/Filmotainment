package com.example.data

object TMDBDemoData {
    val movies = listOf(
        Movie(
            id = 693134,
            title = "Dune: Part Two",
            original_title = "Dune: Part Two",
            poster_path = "/1pdf9S77pZ8mU9956gvA6766v6v.jpg",
            backdrop_path = "/xOMoYj2kg07ZCOg8gEebZ68T7Z5.jpg",
            overview = "Follow the mythic journey of Paul Atreides as he unites with Chani and the Fremen while on a path of revenge against the conspirators who destroyed his family. Facing a choice between the love of his life and the fate of the known universe, he endeavors to prevent a terrible future only he can foresee.",
            release_date = "2024-02-27",
            vote_average = 8.2,
            vote_count = 5420,
            tagline = "Long live the fighters.",
            runtime = 166,
            status = "Released",
            budget = 190000000,
            revenue = 712000000,
            genres = listOf(Genre(12, "Adventure"), Genre(878, "Science Fiction"))
        ),
        Movie(
            id = 872585,
            title = "Oppenheimer",
            original_title = "Oppenheimer",
            poster_path = "/8Gxv2Z72hK7t67gnj2Uv69jTLf.jpg",
            backdrop_path = "/rM5qfU5CunT1r87P68d4vJzG6Qv.jpg",
            overview = "The story of J. Robert Oppenheimer's role in the development of the atomic bomb during World War II.",
            release_date = "2023-07-19",
            vote_average = 8.1,
            vote_count = 8900,
            tagline = "The world forever changes.",
            runtime = 180,
            status = "Released",
            budget = 100000000,
            revenue = 957000000,
            genres = listOf(Genre(18, "Drama"), Genre(36, "History"))
        ),
        Movie(
            id = 157336,
            title = "Interstellar",
            original_title = "Interstellar",
            poster_path = "/gEU2m6GZuZWh93mRv26gcmg2ZOm.jpg",
            backdrop_path = "/xJHbY7gQu677v49f6DQv64I6v6y.jpg",
            overview = "The adventures of a group of explorers who make use of a newly discovered wormhole to surpass the limitations on human space travel and conquer the vast distances involved in an interstellar voyage.",
            release_date = "2014-11-05",
            vote_average = 8.4,
            vote_count = 34500,
            tagline = "Mankind was born on Earth. It was never meant to die here.",
            runtime = 169,
            status = "Released",
            budget = 165000000,
            revenue = 731000000,
            genres = listOf(Genre(12, "Adventure"), Genre(18, "Drama"), Genre(878, "Science Fiction"))
        ),
        Movie(
            id = 324857,
            title = "Spider-Man: Into the Spider-Verse",
            original_title = "Spider-Man: Into the Spider-Verse",
            poster_path = "/iiZZN63i7P2tdww96C8Fa2X06Zg.jpg",
            backdrop_path = "/7d6bB0g44S3674XgUVE656juA05.jpg",
            overview = "Struggling to find his place in the world while juggling school and friends, Brooklyn teenager Miles Morales is unexpectedly bitten by a genetically modified spider and develops superhero powers. After witnessing the death of Spider-Man, Miles must unite with other Spider-heroes from different dimensions to stop a threat to all reality.",
            release_date = "2018-12-06",
            vote_average = 8.4,
            vote_count = 15200,
            tagline = "More than one wears the mask.",
            runtime = 117,
            status = "Released",
            budget = 90000000,
            revenue = 384300000,
            genres = listOf(Genre(28, "Action"), Genre(12, "Adventure"), Genre(16, "Animation"))
        ),
        Movie(
            id = 27205,
            title = "Inception",
            original_title = "Inception",
            poster_path = "/o0lf7wTPehgth6jXb87b98vA77t.jpg",
            backdrop_path = "/8Zg_inception_backdrop.jpg",
            overview = "Cobb, a skilled thief who steals valuable secrets from deep within the subconscious during the dream state, of which he is an expert, is offered a chance to regain his old life as a payment for a task considered to be impossible: \"inception\", the implantation of another person's idea into a target's subconscious.",
            release_date = "2010-07-14",
            vote_average = 8.3,
            vote_count = 35800,
            tagline = "Your mind is the scene of the crime.",
            runtime = 148,
            status = "Released",
            budget = 160000000,
            revenue = 836800000,
            genres = listOf(Genre(28, "Action"), Genre(878, "Science Fiction"), Genre(12, "Adventure"))
        )
    )

    val tvSeries = listOf(
        TvSeries(
            id = 119051,
            name = "Wednesday",
            original_name = "Wednesday",
            poster_path = "/kk8n7vQfN6W9i3eX6f4rby0n96L.jpg",
            backdrop_path = "/iH7vL2v2z4AeezU3m8O8y8r8X0A.jpg",
            overview = "Wednesday Addams is sent to Nevermore Academy, a bizarre boarding school where she attempts to master her emerging psychic ability, thwart a monstrous killing spree that has terrorized the local town, and solve the supernatural mystery that embroiled her parents 25 years ago.",
            first_air_date = "2022-11-23",
            vote_average = 8.5,
            vote_count = 7900,
            tagline = "Snares, scares and Wednesday.",
            number_of_seasons = 1,
            number_of_episodes = 8,
            status = "Returning Series",
            genres = listOf(Genre(9648, "Mystery"), Genre(10765, "Sci-Fi & Fantasy"), Genre(18, "Drama"))
        ),
        TvSeries(
            id = 66732,
            name = "Stranger Things",
            original_name = "Stranger Things",
            poster_path = "/49Wp6mX4bClTBm2vL06m6p6v96L.jpg",
            backdrop_path = "/StrangerThings_backdrop.jpg",
            overview = "When a young boy vanishes, a small town uncovers a mystery involving secret experiments, terrifying supernatural forces and one strange little girl.",
            first_air_date = "2016-07-15",
            vote_average = 8.6,
            vote_count = 17100,
            tagline = "One door can change everything.",
            number_of_seasons = 4,
            number_of_episodes = 34,
            status = "Returning Series",
            genres = listOf(Genre(18, "Drama"), Genre(10765, "Sci-Fi & Fantasy"), Genre(9648, "Mystery"))
        ),
        TvSeries(
            id = 93405,
            name = "Squid Game",
            original_name = "Squid Game",
            poster_path = "/d93405_squid_game.jpg",
            backdrop_path = "/squidgame_backdrop.jpg",
            overview = "Hundreds of cash-strapped players accept a strange invitation to compete in children's games. Inside, a tempting prize awaits — with deadly high stakes.",
            first_air_date = "2021-09-17",
            vote_average = 8.4,
            vote_count = 13500,
            tagline = "45.6 billion won is child's play.",
            number_of_seasons = 2,
            number_of_episodes = 15,
            status = "Returning Series",
            genres = listOf(Genre(28, "Action"), Genre(18, "Drama"), Genre(9648, "Mystery"))
        )
    )

    val demoCastMovie = mapOf(
        693134 to listOf(
            Cast(1, "Timothée Chalamet", "Paul Atreides", "/lhSg98goas6A6BL79U66T7vASs5.jpg"),
            Cast(2, "Zendaya", "Chani", "/7ptTsuGOyU78uJmJm6vTMmXG8Uv.jpg"),
            Cast(3, "Rebecca Ferguson", "Lady Jessica Atreides", "/761986423mJ7TMmXvGTMmXT7Vv.jpg"),
            Cast(4, "Austin Butler", "Feyd-Rautha Harkonnen", "/a9735165mJ7TMmXvGTMmXT7Vv.jpg")
        ),
        872585 to listOf(
            Cast(11, "Cillian Murphy", "J. Robert Oppenheimer", "/lhSG97goas6A6BL79U66T7vASs5.jpg"),
            Cast(12, "Emily Blunt", "Kitty Oppenheimer", "/7ptTsuGOyU78uJmJm6vTMmXG86Yh.jpg"),
            Cast(13, "Matt Damon", "Leslie Groves", "/761986543mJ7TMmXvGTMmXT76Yh.jpg"),
            Cast(14, "Robert Downey Jr.", "Lewis Strauss", "/a9735565mJ7TMmXvGTMmXT76Yh.jpg")
        ),
        157336 to listOf(
            Cast(21, "Matthew McConaughey", "Cooper", "/lhSG97goas6A6BL79U66T7vASs2.jpg"),
            Cast(22, "Anne Hathaway", "Brand", "/7ptTsuGOyU78uJmJm6vTMmXG86Y2.jpg"),
            Cast(23, "Jessica Chastain", "Murphy Cooper", "/761986543mJ7TMmXvGTMmXT76Y2.jpg"),
            Cast(24, "Michael Caine", "Professor Brand", "/a9735565mJ7TMmXvGTMmXT76Y2.jpg")
        )
    )

    val demoCastTv = mapOf(
        119051 to listOf(
            Cast(101, "Jenna Ortega", "Wednesday Addams", "/lhSG101goas6A6BL79U66T7vASs5.jpg"),
            Cast(102, "Emma Myers", "Enid Sinclair", "/7ptTsu102U78uJmJm6vTMmXG86Yh.jpg"),
            Cast(103, "Hunter Doohan", "Tyler Galpin", "/76198103mJ7TMmXvGTMmXT76Yh.jpg"),
            Cast(104, "Percy Hynes White", "Xavier Thorpe", "/a9735104mJ7TMmXvGTMmXT76Yh.jpg")
        ),
        66732 to listOf(
            Cast(201, "Millie Bobby Brown", "Eleven", "/lhSG201goas6A6BL79U66T7vASs5.jpg"),
            Cast(202, "Finn Wolfhard", "Mike Wheeler", "/7ptTsu202U78uJmJm6vTMmXG86Yh.jpg"),
            Cast(203, "Winona Ryder", "Joyce Byers", "/76198203mJ7TMmXvGTMmXT76Yh.jpg")
        )
    )

    val demoSeasons = mapOf(
        119051 to SeasonDetails(
            id = 11905101,
            season_number = 1,
            name = "Season 1",
            overview = "Wednesday's freshman year at Nevermore Academy is full of mystery, secret societies, and monsters.",
            episodes = listOf(
                Episode(119051011, 1, "Wednesday's Child Is Full of Woe", "Wednesday is expelled from her high school and sent to Nevermore Academy.", "/still_w1.jpg", "2022-11-23", 8.2, 1),
                Episode(119051012, 2, "Woe Is the Loneliest Number", "Wednesday gets initiated into a Secret Society and begins investigating the local murders.", "/still_w2.jpg", "2022-11-23", 8.4, 1),
                Episode(119051013, 3, "Friend or Woe", "Wednesday uncovers some secrets regarding the town founders and Nevermore's past.", "/still_w3.jpg", "2022-11-23", 8.5, 1),
                Episode(119051014, 4, "Woe What a Night", "An evening of dancing leads to high school drama and a startling realization.", "/still_w4.jpg", "2022-11-23", 8.7, 1),
                Episode(119051015, 5, "You Reap What You Woe", "When her father Gomez is arrested for a historic murder, Wednesday investigates the truth.", "/still_w5.jpg", "2022-11-23", 8.3, 1),
                Episode(119051016, 6, "Quid Pro Woe", "Wednesday takes the mystery deeper, and her friends throw her a surprise birthday party.", "/still_w6.jpg", "2022-11-23", 8.4, 1),
                Episode(119051017, 7, "If You Don't Woe Me by Now", "Uncle Fester visits town and Wednesday aligns with local law enforcement.", "/still_w7.jpg", "2022-11-23", 8.6, 1),
                Episode(119051018, 8, "A Murder of Woes", "Wednesday confronts the monster and its master in an epic Nevermore showdown.", "/still_w8.jpg", "2022-11-23", 8.9, 1)
            )
        ),
        66732 to SeasonDetails(
            id = 6673201,
            season_number = 1,
            name = "Season 1",
            overview = "In a small town where everyone knows everyone, a peculiar incident starts a chain of events.",
            episodes = listOf(
                Episode(66732011, 1, "Chapter One: The Vanishing of Will Byers", "On his way home from a friend's house, young Will Byers encounters a terrifying creature.", "/still_s1.jpg", "2016-07-15", 8.3, 1),
                Episode(66732012, 2, "Chapter Two: The Weirdo on Maple Street", "A strange girl with shaved head emerges from the woods, and searching groups find clue in forest.", "/still_s2.jpg", "2016-07-15", 8.4, 1),
                Episode(66732013, 3, "Chapter Three: Holly, Jolly", "An increasingly anxious Joyce tries to communicate with Will, while Nancy searches for Barb.", "/still_s3.jpg", "2016-07-15", 8.8, 1),
                Episode(66732014, 4, "Chapter Four: The Body", "Refusing to accept Will is dead, Joyce tries to connect, while Eleven gives the boys a test.", "/still_s4.jpg", "2016-07-15", 8.7, 1),
                Episode(66732015, 5, "Chapter Five: The Flea and the Acrobat", "The boys ask Mr. Clarke how to travel to another dimension. Hopper breaks into Hawkins Lab.", "/still_s5.jpg", "2016-07-15", 8.6, 1),
                Episode(66732016, 6, "Chapter Six: The Monster", "Jonathan sweeps the woods for Nancy, while Steve picks a fight. Eleven rescues Mike from bullies.", "/still_s6.jpg", "2016-07-15", 8.8, 1),
                Episode(66732017, 7, "Chapter Seven: The Bathtub", "The government closes in, and Eleven helps find Will on the 'Upside Down' via a temporary pool.", "/still_s7.jpg", "2016-07-15", 9.1, 1),
                Episode(66732018, 8, "Chapter Eight: The Upside Down", "Hopper and Joyce enter the Upside Down, and the kids defend Nevermore from the Demogorgon.", "/still_s8.jpg", "2016-07-15", 9.3, 1)
            )
        ),
        93405 to SeasonDetails(
            id = 9340501,
            season_number = 1,
            name = "Season 1",
            overview = "Players risk their lives in 6 childhood games for a grand cash prize.",
            episodes = listOf(
                Episode(93405011, 1, "Red Light, Green Light", "Grown men and women enter a stadium playing the deadly childhood game under watching guards.", "/still_sq1.jpg", "2021-09-17", 8.4, 1),
                Episode(93405012, 2, "Hell", "Faced with voting whether to continue or leave, the players elect to call off the games, only to encounter cruel reality.", "/still_sq2.jpg", "2021-09-17", 8.1, 1),
                Episode(93405013, 3, "The Man with the Umbrella", "Players cut out shapes from delicate sugar candies. Detective Jun-ho sneaks into the facility.", "/still_sq3.jpg", "2021-09-17", 8.3, 1),
                Episode(93405014, 4, "Stick to the Team", "The tournament scales into massive Tug-of-War games requiring ultimate strategy and strength.", "/still_sq4.jpg", "2021-09-17", 8.7, 1),
                Episode(93405015, 5, "A Fair World", "Jun-ho matches clues on the island. Trust bonds start breaking in the dormitories.", "/still_sq5.jpg", "2021-09-17", 8.2, 1),
                Episode(93405016, 6, "Gganbu", "A heartbreaking marble contest forces close friends to fight against each other till elimination.", "/still_sq6.jpg", "2021-09-17", 9.2, 1)
            )
        )
    )
}
