package com.homies.men.ui.screens.seekhelp

import com.homies.men.data.model.Comment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SeekHelpCareTeamTriggerTest {

    private fun comment(id: String, userId: String, isMine: Boolean = false) = Comment(
        id = id,
        postId = "post_1",
        userId = userId,
        name = "Anonymous Member",
        isMine = isMine,
        content = "Supportive reply $id"
    )

    @Test
    fun `does not trigger with fewer than 4 comments from other members`() {
        val comments = listOf(
            comment("c1", "other_1"),
            comment("c2", "other_2"),
            comment("c3", "other_3")
        )
        assertEquals(3, countEligibleOtherMemberComments("author_1", comments))
        assertFalse(shouldShowCareTeamInvitation("author_1", comments))
    }

    @Test
    fun `excludes post author own replies from 4-comment trigger count`() {
        val comments = listOf(
            comment("c1", "other_1"),
            comment("c2", "author_1", isMine = true),
            comment("c3", "other_2"),
            comment("c4", "author_1", isMine = true),
            comment("c5", "other_3")
        )
        assertEquals(3, countEligibleOtherMemberComments("author_1", comments))
        assertFalse(shouldShowCareTeamInvitation("author_1", comments))
    }

    @Test
    fun `triggers once 4 comments from other members are received`() {
        val comments = listOf(
            comment("c1", "other_1"),
            comment("c2", "other_2"),
            comment("c3", "other_3"),
            comment("c4", "other_4")
        )
        assertEquals(4, countEligibleOtherMemberComments("author_1", comments))
        assertTrue(shouldShowCareTeamInvitation("author_1", comments))
    }

    @Test
    fun `remains true without duplicating when more than 4 other-member comments arrive`() {
        val comments = (1..9).map { comment("c$it", "other_$it") }
        assertEquals(9, countEligibleOtherMemberComments("author_1", comments))
        assertTrue(shouldShowCareTeamInvitation("author_1", comments))
    }
}
