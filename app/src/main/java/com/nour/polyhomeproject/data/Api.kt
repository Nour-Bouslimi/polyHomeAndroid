package com.nour.polyhomeproject.data

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
class Api {
    public inline fun <reified T> get(
        path: String,
        crossinline onSuccess: (Int, T?) -> Unit,
        securityToken: String? = null,
        crossinline onError: (IOException) -> Unit = { throw it }
    )
    {
        request<T, Unit>(path, "GET", onSuccess, null, securityToken, onError)
    }

    public inline fun <reified K, reified T>post(
        path: String,
        data: K,
        crossinline onSuccess: (Int, T?) -> Unit,
        securityToken: String? = null,
        crossinline onError: (IOException) -> Unit = { throw it }
    )
    {
        request<T, K>(path, "POST", onSuccess, data, securityToken, onError);
    }

    public inline fun <reified K>post(
        path: String,
        data: K,
        crossinline onSuccess: (Int) -> Unit,
        securityToken: String? = null,
        crossinline onError: (IOException) -> Unit = { throw it }
    )
    {
        request<K>(path, "POST", onSuccess, data, securityToken, onError);
    }

    public inline fun <reified K>put(path: String, data: K, crossinline onSuccess: (Int) -> Unit, securityToken: String? = null)
    {
        request<K>(path, "PUT", onSuccess, data, securityToken);
    }

    public inline fun delete(path: String, crossinline onSuccess: (Int) -> Unit, securityToken: String? = null)
    {
        request<Unit>(path, "DELETE", onSuccess, null, securityToken);
    }

    public inline fun<reified K> delete(
        path: String,
        data: K,
        crossinline onSuccess: (Int) -> Unit,
        securityToken: String? = null,
        crossinline onError: (IOException) -> Unit = { throw it }
    )
    {
        request<K>(path, "DELETE", onSuccess, data, securityToken, onError)
    }

    inline fun <reified T, reified K>request(
        path: String,
        method: String,
        crossinline onSuccess: (Int, T?) -> Unit,
        data: K? = null,
        securityToken: String? = null,
        crossinline onError: (IOException) -> Unit = { throw it })
    {
        CoroutineScope(Dispatchers.IO).launch {
            var connection: HttpURLConnection? = null
            try {
                connection = prepareConnection<K>(path, method, data, securityToken)
                val responseCode = connection.responseCode
                val response = if (responseCode == 200) processData<T>(connection) else null
                onSuccess(responseCode, response)
            } catch (error: IOException) {
                onError(error)
            } finally {
                connection?.disconnect()
            }
        }
    }

    inline fun <reified K>request(
        path: String,
        method: String,
        crossinline onSuccess: (Int) -> Unit,
        data: K? = null,
        securityToken: String? = null,
        crossinline onError: (IOException) -> Unit = { throw it })
    {
        CoroutineScope(Dispatchers.IO).launch {
            var connection: HttpURLConnection? = null
            try {
                connection = prepareConnection<K>(path, method, data, securityToken)
                onSuccess(connection.responseCode)
            } catch (error: IOException) {
                onError(error)
            } finally {
                connection?.disconnect()
            }
        }
    }

    inline fun <reified K> prepareConnection(path: String, method: String, data: K? = null, securityToken: String? = null): HttpURLConnection
    {
        val url = URL(path);
        val connection = url.openConnection() as HttpURLConnection;
        connection.requestMethod = method;
        connection.setRequestProperty("Content-Type", "application/json");

        if (securityToken != null) {
            connection.setRequestProperty("Authorization", "Bearer $securityToken")
        }

        if (securityToken != null) {
            connection.setRequestProperty("Authorization", "Bearer $securityToken")
        }

        if (securityToken != null) {
            connection.setRequestProperty("Authorization", "Bearer $securityToken")
        }

        if(data != null)
        {
            val json = toJSON<K>(data);

            val outputInBytes = json.toByteArray();
            connection.outputStream.write(outputInBytes);
            connection.outputStream.close();
        }

        return connection;
    }

    inline fun <reified T> processData(connection: HttpURLConnection): T?
    {
        val reader = BufferedReader(InputStreamReader(connection.inputStream));
        val jsonData = reader.readText();

        try {
            return parseJSON<T>(jsonData);
        }
        catch(e: Exception)
        {
            return null
        }
    }

    inline fun <reified T>parseJSON(jsonData: String): T
    {
        val typeToken = object: TypeToken<T>() {} .type;
        return Gson().fromJson(jsonData, typeToken);
    }

    inline fun <reified K>toJSON(data: K): String
    {
        val typeToken = object: TypeToken<K>() {} .type;
        return Gson().toJson(data, typeToken);
    }
}