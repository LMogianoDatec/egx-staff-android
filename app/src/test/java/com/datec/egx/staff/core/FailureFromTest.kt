package com.datec.egx.staff.core

import com.datec.egx.staff.core.networking.failure.Failure
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class FailureFromTest {

    @Test
    fun `Failure passthrough`() {
        val f = Failure.Network()
        assertEquals(f, Failure.from(f))
    }

    @Test
    fun `HttpException 401 maps to Unauthorized`() {
        val result = Failure.from(makeHttpException(401))
        assertTrue(result is Failure.Unauthorized)
    }

    @Test
    fun `HttpException 403 maps to Forbidden`() {
        val result = Failure.from(makeHttpException(403))
        assertTrue(result is Failure.Forbidden)
    }

    @Test
    fun `HttpException 404 maps to NotFound`() {
        val result = Failure.from(makeHttpException(404))
        assertTrue(result is Failure.NotFound)
    }

    @Test
    fun `HttpException 500 maps to Server`() {
        val result = Failure.from(makeHttpException(500))
        assertTrue(result is Failure.Server)
        assertEquals(500, (result as Failure.Server).code)
    }

    @Test
    fun `SocketTimeoutException maps to Timeout`() {
        val result = Failure.from(SocketTimeoutException("timeout"))
        assertTrue(result is Failure.Timeout)
    }

    @Test
    fun `IOException maps to Network`() {
        val result = Failure.from(IOException("io error"))
        assertTrue(result is Failure.Network)
    }

    @Test
    fun `generic exception maps to Unknown`() {
        val result = Failure.from(RuntimeException("unexpected"))
        assertTrue(result is Failure.Unknown)
    }

    private fun makeHttpException(code: Int): HttpException {
        val response = Response.error<Any>(code, okhttp3.ResponseBody.create(null, ""))
        return HttpException(response)
    }
}
