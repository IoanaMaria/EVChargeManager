package com.example.evchargemanager.kuksa


import io.grpc.ManagedChannel
import io.grpc.StatusException
import io.grpc.StatusRuntimeException
import io.grpc.okhttp.OkHttpChannelBuilder

//import org.eclipse.kuksa.val.v2.GetServerInfoRequest
//import org.eclipse.kuksa.val.v2.GetValueRequest
//import org.eclipse.kuksa.val.v2.SignalID
//import org.eclipse.kuksa.val.v2.VALGrpc
//import org.eclipse.kuksa.val.v2.Value
import org.eclipse.kuksa.`val`.v2.GetServerInfoRequest
import org.eclipse.kuksa.`val`.v2.GetValueRequest
import org.eclipse.kuksa.`val`.v2.SignalID
import org.eclipse.kuksa.`val`.v2.VALGrpc
import org.eclipse.kuksa.`val`.v2.Value
import java.util.concurrent.TimeUnit
import com.example.evchargemanager.kuksa.dto.KuksaValue
import com.example.evchargemanager.kuksa.dto.KuksaWriteValue
import com.google.protobuf.Timestamp
import org.eclipse.kuksa.`val`.v2.ActuateRequest
import org.eclipse.kuksa.`val`.v2.Datapoint
import org.eclipse.kuksa.`val`.v2.GetValuesRequest
import org.eclipse.kuksa.`val`.v2.PublishValueRequest
import org.eclipse.kuksa.`val`.v2.StringArray
import java.time.Instant

/**
 * Small synchronous VAL v2 client. All calls are made from Dispatchers.IO by the ViewModel.
 *
 * The generated protobuf classes decode GetValueResponse -> Datapoint -> Value. This replaces
 * the original hand-written byte decoder that caused "INTERNAL: failed to decode Protobuf message".
 */

class KuksaValClient {
    private var channel: ManagedChannel? = null
    private var stub: VALGrpc.VALBlockingStub? = null

    /** Opens a plaintext gRPC channel and proves that VAL v2 is reachable. */
    fun connect(host: String, port: Int): String {
        require(host.isNotBlank()) { "Databroker host must not be blank" }
        require(port in 1..65535) { "Port must be between 1 and 65535" }

        close()
        val newChannel = OkHttpChannelBuilder.forAddress(host, port)
            .usePlaintext()
            .keepAliveTime(30, TimeUnit.SECONDS)
            .build()
        channel = newChannel
        stub = VALGrpc.newBlockingStub(newChannel)

        return try {
            val response = requireNotNull(stub)
                .withDeadlineAfter(3, TimeUnit.SECONDS)
                .getServerInfo(GetServerInfoRequest.getDefaultInstance())
            listOf(response.name, response.version)
                .filter { it.isNotBlank() }
                .joinToString(" ")
                .ifBlank { "KUKSA VAL v2" }
        } catch (error: Exception) {
            close()
            throw IllegalStateException(readableGrpcError(error), error)
        }
    }

    /** Reads one signal by VSS path and returns a Kotlin domain value. */
    fun getValue(path: String): KuksaValue {
        val activeStub = checkNotNull(stub) { "KUKSA VAL client is not connected" }
        val request = GetValueRequest.newBuilder()
            .setSignalId(SignalID.newBuilder().setPath(path))
            .build()

        return try {
            val response = activeStub
                .withDeadlineAfter(2, TimeUnit.SECONDS)
                .getValue(request)
            if (!response.hasDataPoint() || !response.dataPoint.hasValue()) {
                KuksaValue.NotAvailable
            } else {
                decodeValue(response.dataPoint.value)
            }
        } catch (error: Exception) {
            throw IllegalStateException("$path: ${readableGrpcError(error)}", error)
        }
    }

    /** Reads many signals in one call. The result has the same order as [paths]. */
    fun getValues(paths: List<String>): List<KuksaValue> {
        val activeStub = checkNotNull(stub) { "KUKSA VAL client is not connected" }
        val request = GetValuesRequest.newBuilder()
            .addAllSignalIds(paths.map { SignalID.newBuilder().setPath(it).build() })
            .build()
        return try {
            activeStub.withDeadlineAfter(2, TimeUnit.SECONDS)
                .getValues(request)
                .dataPointsList
                .map { if (it.hasValue()) decodeValue(it.value) else KuksaValue.NotAvailable }
        } catch (error: Exception) {
            throw IllegalStateException(readableGrpcError(error), error)
        }
    }

    /** Asks the databroker to actuate. A provider has to own the signal, or this fails with UNAVAILABLE. */
    fun actuate(path: String, value: KuksaWriteValue) {
        val activeStub = checkNotNull(stub) { "KUKSA VAL client is not connected" }
        val request = ActuateRequest.newBuilder()
            .setSignalId(SignalID.newBuilder().setPath(path))
            .setValue(value.toProto())
            .build()
        try {
            activeStub.withDeadlineAfter(2, TimeUnit.SECONDS).actuate(request)
        } catch (error: Exception) {
            throw IllegalStateException("$path: ${readableGrpcError(error)}", error)
        }
    }

    /** Sets the current value of a signal directly. */
    fun publishValue(path: String, value: KuksaWriteValue) {
        val activeStub = checkNotNull(stub) { "KUKSA VAL client is not connected" }
        val now = Instant.now()
        val datapoint = Datapoint.newBuilder()
            .setTimestamp(Timestamp.newBuilder().setSeconds(now.epochSecond).setNanos(now.nano))
            .setValue(value.toProto())
            .build()
        val request = PublishValueRequest.newBuilder()
            .setSignalId(SignalID.newBuilder().setPath(path))
            .setDataPoint(datapoint)
            .build()
        try {
            activeStub.withDeadlineAfter(2, TimeUnit.SECONDS).publishValue(request)
        } catch (error: Exception) {
            throw IllegalStateException("$path: ${readableGrpcError(error)}", error)
        }
    }

    private fun KuksaWriteValue.toProto(): Value = when (this) {
        is KuksaWriteValue.Uint32 -> Value.newBuilder().setUint32(value).build()
        is KuksaWriteValue.Text -> Value.newBuilder().setString(value).build()
        is KuksaWriteValue.BooleanValue -> Value.newBuilder().setBool(value).build()
        is KuksaWriteValue.FloatValue -> Value.newBuilder().setFloat(value).build()
        is KuksaWriteValue.TextList -> Value.newBuilder()
            .setStringArray(StringArray.newBuilder().addAllValues(value))
            .build()
    }

    /** Uses the generated oneof discriminator; no field-number parsing is done by app code. */
    private fun decodeValue(value: Value): KuksaValue = when (value.typedValueCase) {
        Value.TypedValueCase.STRING -> KuksaValue.Text(value.string)
        Value.TypedValueCase.BOOL -> KuksaValue.BooleanValue(value.bool)
        Value.TypedValueCase.INT32 -> KuksaValue.NumberValue(value.int32.toDouble())
        Value.TypedValueCase.INT64 -> KuksaValue.NumberValue(value.int64.toDouble())
        Value.TypedValueCase.UINT32 -> KuksaValue.NumberValue(value.uint32.toDouble())
        Value.TypedValueCase.UINT64 -> KuksaValue.NumberValue(value.uint64.toDouble())
        Value.TypedValueCase.FLOAT -> KuksaValue.NumberValue(value.float.toDouble())
        Value.TypedValueCase.DOUBLE -> KuksaValue.NumberValue(value.double)
        Value.TypedValueCase.STRING_ARRAY -> KuksaValue.TextList(value.stringArray.valuesList)
        Value.TypedValueCase.BOOL_ARRAY -> KuksaValue.TextList(value.boolArray.valuesList.map(Boolean::toString))
        Value.TypedValueCase.INT32_ARRAY -> KuksaValue.TextList(value.int32Array.valuesList.map(Int::toString))
        Value.TypedValueCase.INT64_ARRAY -> KuksaValue.TextList(value.int64Array.valuesList.map(Long::toString))
        Value.TypedValueCase.UINT32_ARRAY -> KuksaValue.TextList(value.uint32Array.valuesList.map { it.toUInt().toString() })
        Value.TypedValueCase.UINT64_ARRAY -> KuksaValue.TextList(value.uint64Array.valuesList.map { it.toULong().toString() })
        Value.TypedValueCase.FLOAT_ARRAY -> KuksaValue.TextList(value.floatArray.valuesList.map(Float::toString))
        Value.TypedValueCase.DOUBLE_ARRAY -> KuksaValue.TextList(value.doubleArray.valuesList.map(Double::toString))
        else -> KuksaValue.NotAvailable
    }

    fun close() {
        stub = null
        channel?.shutdownNow()
        channel = null
    }

    private fun readableGrpcError(error: Exception): String {
        val status = when (error) {
            is StatusRuntimeException -> error.status
            is StatusException -> error.status
            else -> null
        }
        return if (status != null) {
            "${status.code}: ${status.description ?: error.message ?: "gRPC request failed"}"
        } else {
            error.message ?: error.javaClass.simpleName
        }
    }
}
