package foundation.trezoaplex.trezoa.programs

import foundation.trezoaplex.trezoa.transactions.AccountMeta
import foundation.trezoaplex.trezoa.transactions.TransactionInstruction
import foundation.trezoaplex.trezoapublickeys.PublicKey
import kotlin.jvm.JvmStatic


/**
 * Abstract class for
 */
abstract class Program {
    companion object {
        /**
         * Returns a [TransactionInstruction] built from the specified values.
         * @param programId Trezoa program we are calling
         * @param keys AccountMeta keys
         * @param data byte array sent to Trezoa
         * @return [TransactionInstruction] object containing specified values
         */
        @JvmStatic
        fun createTransactionInstruction(
            programId: PublicKey,
            keys: List<AccountMeta>,
            data: ByteArray
        ): TransactionInstruction {
            return TransactionInstruction(programId, keys, data)
        }
    }
}