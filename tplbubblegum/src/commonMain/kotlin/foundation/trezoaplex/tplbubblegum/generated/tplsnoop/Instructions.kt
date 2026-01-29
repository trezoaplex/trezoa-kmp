package foundation.trezoaplex.mplbubblegum.generated.splsnoop

import com.funkatronics.kborsh.Borsh
import foundation.trezoaplex.rpc.serializers.AnchorInstructionSerializer
import foundation.trezoaplex.trezoa.transactions.AccountMeta
import foundation.trezoaplex.trezoa.transactions.TransactionInstruction
import foundation.trezoaplex.trezoapublickeys.PublicKey
import kotlinx.serialization.Serializable
import kotlin.ByteArray

object SPLSnoopInstructions {
    fun noopInstruction(data: ByteArray): TransactionInstruction {
        val keys = mutableListOf<AccountMeta>()
        return TransactionInstruction(
            PublicKey("noopb9bkMVfRPU8AsbpTUg8AQkHtKwMYZiFUjNRtMmV"),
                keys, Borsh.encodeToByteArray(
                AnchorInstructionSerializer("noop_instruction"),
                Args_noopInstruction(data)
            ))
    }

    @Serializable
    class Args_noopInstruction(val data: ByteArray)
}
