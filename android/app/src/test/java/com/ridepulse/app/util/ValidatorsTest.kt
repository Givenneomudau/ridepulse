package com.ridepulse.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class ValidatorsTest {

    // ---------- Email ----------

    @Test
    fun `emailError returns null for a valid email`() {
        assertNull(Validators.emailError("jane@example.com"))
    }

    @Test
    fun `emailError flags blank input`() {
        assertNotNull(Validators.emailError(""))
    }

    @Test
    fun `emailError flags missing at-sign`() {
        assertNotNull(Validators.emailError("janeexample.com"))
    }

    @Test
    fun `emailError flags missing domain`() {
        assertNotNull(Validators.emailError("jane@"))
    }

    // ---------- Password ----------

    @Test
    fun `passwordError returns null for a strong password`() {
        assertNull(Validators.passwordError("SuperSecret123"))
    }

    @Test
    fun `passwordError flags passwords under 8 characters`() {
        val error = Validators.passwordError("Ab1")
        assertNotNull(error)
        assertEquals("Password must be at least 8 characters", error)
    }

    @Test
    fun `passwordError flags passwords with no digit`() {
        val error = Validators.passwordError("NoDigitsHere")
        assertNotNull(error)
        assertEquals("Password must include at least one number", error)
    }

    @Test
    fun `passwordError flags blank input`() {
        assertNotNull(Validators.passwordError(""))
    }

    // ---------- Name ----------

    @Test
    fun `nameError returns null for a valid name`() {
        assertNull(Validators.nameError("Jane Doe"))
    }

    @Test
    fun `nameError flags single-character names`() {
        assertNotNull(Validators.nameError("J"))
    }

    @Test
    fun `nameError flags blank input`() {
        assertNotNull(Validators.nameError("   "))
    }

    // ---------- Confirm password ----------

    @Test
    fun `confirmPasswordError returns null when passwords match`() {
        assertNull(Validators.confirmPasswordError("SuperSecret123", "SuperSecret123"))
    }

    @Test
    fun `confirmPasswordError flags mismatched passwords`() {
        assertNotNull(Validators.confirmPasswordError("SuperSecret123", "DifferentPass1"))
    }

    @Test
    fun `confirmPasswordError flags blank confirmation`() {
        assertNotNull(Validators.confirmPasswordError("SuperSecret123", ""))
    }
}
