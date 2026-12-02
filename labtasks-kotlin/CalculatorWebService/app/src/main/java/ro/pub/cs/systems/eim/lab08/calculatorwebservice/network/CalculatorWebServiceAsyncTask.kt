package ro.pub.cs.systems.eim.lab08.calculatorwebservice.network

import android.os.AsyncTask
import android.util.Log
import android.widget.TextView
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.HttpUrl.Companion.toHttpUrl
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.general.Constants

class CalculatorWebServiceAsyncTask(
    private val resultTextView: TextView
) : AsyncTask<String, Void, String>() {

    override fun doInBackground(vararg params: String?): String {

        val operator1 = params[0]?.trim().orEmpty()
        val operator2 = params[1]?.trim().orEmpty()
        val operation = params[2].orEmpty()
        val method = params[3]?.toIntOrNull() ?: 0

        // Check if the fields are empty
        if (operator1.isEmpty() || operator2.isEmpty()) {
            return Constants.ERROR_MESSAGE_EMPTY
        }

        // Check if the values are valid numbers
        if (operator1.toDoubleOrNull() == null ||
            operator2.toDoubleOrNull() == null) {
            return "Please enter valid numbers!"
        }

        val client = OkHttpClient()

        try {

            val request: Request

            if (method == Constants.GET_OPERATION) {

                // GET request
                val url = Constants.GET_WEB_SERVICE_ADDRESS
                    .toHttpUrl()
                    .newBuilder()
                    .addQueryParameter(
                        Constants.OPERATION_ATTRIBUTE,
                        operation
                    )
                    .addQueryParameter(
                        Constants.OPERATOR1_ATTRIBUTE,
                        operator1
                    )
                    .addQueryParameter(
                        Constants.OPERATOR2_ATTRIBUTE,
                        operator2
                    )
                    .build()

                request = Request.Builder()
                    .url(url)
                    .get()
                    .build()

            } else {

                // POST request
                val requestBody = FormBody.Builder()
                    .add(
                        Constants.OPERATION_ATTRIBUTE,
                        operation
                    )
                    .add(
                        Constants.OPERATOR1_ATTRIBUTE,
                        operator1
                    )
                    .add(
                        Constants.OPERATOR2_ATTRIBUTE,
                        operator2
                    )
                    .build()

                request = Request.Builder()
                    .url(Constants.POST_WEB_SERVICE_ADDRESS)
                    .post(requestBody)
                    .build()
            }

            client.newCall(request).execute().use { response ->

                if (!response.isSuccessful) {
                    return "HTTP error: ${response.code}"
                }

                val result = response.body?.string().orEmpty()

                Log.d(Constants.TAG, "Result: $result")

                return result
            }

        } catch (exception: Exception) {

            Log.e(
                Constants.TAG,
                "Request failed",
                exception
            )

            return "Error: ${exception.message}"
        }
    }

    override fun onPostExecute(result: String?) {
        resultTextView.text = result ?: "No response"
    }
}