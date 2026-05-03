package de.seuhd.worldcup

import kotlinx.serialization.Serializable

@Serializable
data class WorldCupData(
    val tournament: String,
    val groups: List<Group>,
    val knockouts: List<Knockout>
)

@Serializable
data class Group(
    val name: String,
    val teams: List<Team>,
    val matches: List<Match>
)

@Serializable
data class Team(
    val id: String,
    val name: String,
)

@Serializable
data class Match(
    val matchId: Int,
    val round: String,
    val date: String,
    val homeTeam: String,
    val awayTeam: String,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val ground: String
)

@Serializable
data class Knockout(
    val matchId: Int,
    val round: String,
    val date: String,
    val homePlaceholder: String,
    val awayPlaceholder: String,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val ground: String
)

data class TeamStanding(
    val id: String,
    val name: String,
    val groupName: String,
    var mp: Int = 0,
    var wins: Int = 0,
    var draws: Int = 0,
    var losses: Int = 0,
    var gf: Int = 0,
    var ga: Int = 0,
) {
    val gd: Int get() = gf - ga
    val pts: Int get() = wins * 3 + draws * 1
}