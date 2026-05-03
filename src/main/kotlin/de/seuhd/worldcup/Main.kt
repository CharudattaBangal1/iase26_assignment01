package de.seuhd.worldcup

import kotlinx.serialization.json.Json
import kotlin.system.exitProcess

fun main() {
    //TODO: Load JSON data
    //TODO: Implement interactive menu
    val jsonText = object {}.javaClass.getResourceAsStream("/world_cup_2026_full_data.json")
        ?.bufferedReader()
        ?.readText()
        ?: error("Could not load JSON file")

    val worldCupData = Json.decodeFromString<WorldCupData>(jsonText)
    while (true) {
        println("===== FIFA World Cup 2026 !! Betting Console =====")
        println("1) Show Standings")
        println("2) Show Matches")
        println("3) Place Bets")
        println("4) Show Betting Score")
        println("5) Exit")
        println("= = = == = = = = = == = = = = = == = = = = = == = = = = = == = = = = = == = = = = = == = =")

        println("Choose an option (1 to 5):")
        val userInput = readln().toIntOrNull()

        if (userInput == null) {
            println("Please enter a valid input!!\n")
        }
        else {
        when (userInput) {
            1 -> showStandings(worldCupData.groups)
            2 -> showMatches(worldCupData.groups)
            3 -> placeBets(worldCupData.groups)
            4 -> showBettingScore(worldCupData.groups)
            5 -> {
                println("Exiting the console thank you!!!")
                exitProcess(0)
            }

            else -> println("Wrong input!, try again\n")
        }
    }
    }
}

/* -------------------------------------------------------------
   1) Show Standings
   ------------------------------------------------------------- */
var bets = mutableMapOf<Int, Int>()
var groupToBet: String? = ""

private fun showStandings(allGroups: List<Group>) {
    println("Enter group name or 'all':")
    val inp = readln().trim()
    val groupsToShow = if (inp.lowercase() == "all") {
        allGroups
    } else {
        allGroups.filter { it.name.equals(inp, ignoreCase = true) }
    }

    if (groupsToShow.isEmpty()) {
        println("Group '$inp' not found.")
        println()
        return
    }

    for (group in groupsToShow) {
        val standings = mutableListOf<TeamStanding>()

        for (team in group.teams) {
            standings.add(TeamStanding(id = team.id, name = team.name, groupName = group.name))
        }

        for (match in group.matches) {
            val homeStanding = standings.find { it.id == match.homeTeam }
            val awayStanding = standings.find { it.id == match.awayTeam }

            if (match.homeScore == null || match.awayScore == null)
                continue

            homeStanding?.mp++
            awayStanding?.mp++

            if (match.homeScore > match.awayScore) {
                homeStanding?.wins++
                awayStanding?.losses++
            } else if (match.awayScore > match.homeScore) {
                homeStanding?.losses++
                awayStanding?.wins++
            } else {
                homeStanding?.draws++
                awayStanding?.draws++
            }

            homeStanding?.gf = (homeStanding.gf) + match.homeScore // Goal for
            homeStanding?.ga = (homeStanding.ga) + match.awayScore // Goal against

            awayStanding?.gf = (awayStanding.gf) + match.awayScore
            awayStanding?.ga = (awayStanding.ga) + match.homeScore
        }

        val sortedStandings = standings.sortedWith(compareByDescending<TeamStanding> { it.pts }
            .thenByDescending { it.gd })

        var pos = 1
        println()
        println("===== ${group.name} =====")
        println(
            "${"Sr.".padEnd(5)}${"Team Name".padEnd(20)}${"ID".padEnd(8)}${"MP".padEnd(6)}${"W".padEnd(6)}${
                "D".padEnd(
                    6
                )
            }${"L".padEnd(6)}${"GF".padEnd(6)}${"GA".padEnd(6)}${"GD".padEnd(6)}${"PTS".padEnd(6)}"
        )

        for (standing in sortedStandings) {
            print((pos++).toString().padEnd(5))
            print(standing.name.padEnd(20))
            print(standing.id.padEnd(8))
            print(standing.mp.toString().padEnd(6))
            print(standing.wins.toString().padEnd(6))
            print(standing.draws.toString().padEnd(6))
            print(standing.losses.toString().padEnd(6))
            print(standing.gf.toString().padEnd(6))
            print(standing.ga.toString().padEnd(6))
            print(standing.gd.toString().padEnd(6))
            print(standing.pts.toString().padEnd(6))
            println()
        }
    }
    println()
}

/* -------------------------------------------------------------
   2) Show Matches
   ------------------------------------------------------------- */
private fun showMatches(allGroups: List<Group>) {
    println("Which group's matches you want to see??")
    val grpInp = readln().trim()

    val grp = allGroups.find { it.name.equals(grpInp, ignoreCase = true) }

    if (grp == null) {
        println("Group '$grpInp' not found.")
        println()
        return
    }
    for (match in grp.matches) {

        val score = if (match.homeScore != null && match.awayScore != null)
            "${match.homeScore} - ${match.awayScore}"
        else
            "vs"

        println("${match.date} | ${match.homeTeam} $score ${match.awayTeam} | ${match.ground}")
    }
    println()
}

/* -------------------------------------------------------------
   3) Place Bets
   ------------------------------------------------------------- */
private fun placeBets(allGroups: List<Group>) {
    println()
    println("On which group do you want to place bet??")
    groupToBet = readln()

    val grp = allGroups.find { it.name.equals(groupToBet, ignoreCase = true) }

    if (grp == null) {
        println("Group '$groupToBet' not found.")
        return
    }
    println("1 for Home team win, 2 for Away team win, 0 for draw")
    for (match in grp.matches) {
        println("Your bet for matchId: ${match.matchId} which is ${match.homeTeam} vs ${match.awayTeam} is: ")
        val bet = readln().toIntOrNull()
        if (bet==null || bet !in listOf(0, 1, 2)) {
            println("Invalid input, please enter 0, 1 or 2")
            continue
        } else {
            bets[match.matchId] = bet
        }
    }
    println("Thank you for placing bets. You bets have been successfully placed.")
    println()
}

/* -------------------------------------------------------------
   4) Show Betting Score
   ------------------------------------------------------------- */
private fun showBettingScore(allGroups: List<Group>) {
    println()
    if (bets.isEmpty()) {
        println("No bets placed yet.")
        println()
        return
    }
    var points = 0
    var correct = 0
    var incorrect = 0
    val grp = allGroups.find { it.name.equals(groupToBet, ignoreCase = true) }

    if (grp == null) {
        println("Group '${groupToBet}' not found.")
        return
    }
    for (match in grp.matches) {
        val homeScore = match.homeScore
        val awayScore = match.awayScore
        var winner = 0 // already 0
        val bet = bets[match.matchId]

        if (homeScore == null || awayScore == null) {
            continue
        } else if (homeScore > awayScore) {
            winner = 1
        } else if (homeScore < awayScore) {
            winner = 2
        }
        if (winner == bet) {
            points += 1
            correct += 1
            println("Match ${match.matchId} (${match.homeTeam} vs ${match.awayTeam}): You won")
        } else {
            incorrect += 1
            println("Match ${match.matchId} (${match.homeTeam} vs ${match.awayTeam}): You lose")
        }
    }

    if (correct == 0 && incorrect == 0) {
        println("No matches have been played yet, hence cannot calculate betting score.\n")
        return
    }

    println("Correct predictions: $correct")
    println("Incorrect predictions: $incorrect")
    println("Your total points: $points")
    println()
}

// For testing purposes

fun calculateStandings(group: Group): List<TeamStanding> {
    val standings = mutableListOf<TeamStanding>()

    for(team in group.teams){
        standings.add(TeamStanding(id = team.id, name = team.name, groupName = group.name))
    }

    for(match in group.matches){
        val homeStanding = standings.find{ it.id == match.homeTeam }
        val awayStanding = standings.find{ it.id == match.awayTeam }

        if(match.homeScore == null || match.awayScore == null)
            continue

        homeStanding?.mp++
        awayStanding?.mp++

        val homeScore = match.homeScore
        val awayScore = match.awayScore

        if(homeScore > awayScore) {
            homeStanding?.wins++
            awayStanding?.losses++
        } else if(awayScore > homeScore) {
            homeStanding?.losses++
            awayStanding?.wins++
        } else {
            homeStanding?.draws++
            awayStanding?.draws++
        }

        homeStanding?.gf = (homeStanding.gf) + homeScore
        homeStanding?.ga = (homeStanding.ga) + awayScore
        awayStanding?.gf = (awayStanding.gf) + awayScore
        awayStanding?.ga = (awayStanding.ga) + homeScore
    }

    return standings.sortedWith(compareByDescending<TeamStanding> { it.pts }
        .thenByDescending { it.gd })
}
