package com.keyfather.app.vault

import org.junit.Assert.assertEquals
import org.junit.Test

class GroupByTargetTest {
    private val github = EntryTarget.App("GitHub", "github")

    private fun login(
        id: Long,
        target: EntryTarget,
    ) = Credential(id, target, "user$id", "x")

    @Test
    fun accountsForOneAppShareAGroupInTheOrderAdded() {
        val groups =
            groupByTarget(
                listOf(login(0, github), login(1, EntryTarget.App("Bank")), login(2, github)),
            )

        assertEquals(listOf("GitHub", "Bank"), groups.map { it.target.name })
        assertEquals(listOf(0L, 2L), groups.first().accounts.map { it.id })
    }

    @Test
    fun aTypedNameJoinsThePickedAppAndKeepsItsLogo() {
        val group = groupByTarget(listOf(login(0, EntryTarget.App("github")), login(1, github))).single()

        assertEquals(github, group.target)
        assertEquals(2, group.accounts.size)
    }

    @Test
    fun anAppAndAWebsiteStaySeparate() {
        val entries = listOf(login(0, github), login(1, EntryTarget.Website("github")))

        assertEquals(2, groupByTarget(entries).size)
    }
}
