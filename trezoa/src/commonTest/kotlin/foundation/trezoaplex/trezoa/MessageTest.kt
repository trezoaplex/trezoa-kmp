package foundation.trezoaplex.trezoa

import com.trezoaplex.signer.Signer
import com.trezoa.publickey.PublicKey
import com.trezoa.publickey.TrezoaPublicKey
import foundation.trezoaplex.base58.decodeBase58
import foundation.trezoaplex.rpc.RPC
import foundation.trezoaplex.trezoaeddsa.TrezoaEddsa
import foundation.trezoaplex.trezoa.MemoProgram.writeUtf8
import foundation.trezoaplex.trezoa.transactions.AccountMeta
import foundation.trezoaplex.trezoa.transactions.TrezoaTransactionBuilder
import foundation.trezoaplex.trezoa.transactions.Transaction
import foundation.trezoaplex.trezoa.transactions.TransactionInstruction
import foundation.trezoaplex.trezoaeddsa.Keypair
import kotlinx.coroutines.test.runTest
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull

class MessageTest {

    @OptIn(ExperimentalEncodingApi::class)
    @Test
    fun transactionBuilderTest() = runTest {
        val memo = "Test memo"
        val transaction: Transaction = TrezoaTransactionBuilder()
            .addInstruction(
                writeUtf8(
                    signer().publicKey,
                    memo
                )
            )
            .setRecentBlockHash("Eit7RCyhUixAe2hGBS8oqnw59QK3kgMMjfLME5bm9wRn")
            .setSigners(listOf(signer()))
            .build()

        assertEquals(
            "AV6w4Af9PSHhNsTSal4vlPF7Su9QXgCVyfDChHImJITLcS5BlNotKFeMoGw87VwjS3eNA2JCL+MEoReynCNbWAoBAAECBhrZ0FOHFUhTft4+JhhJo9+3/QL6vHWyI8jkatuFPQwFSlNQ+F3IgtYUpVZyeIopbd8eq6vQpgZ4iEky9O72oMviiMGZlPAy5mIJT92z865aQ2ipBrulSCScEzmEJkX1AQEBAAlUZXN0IG1lbW8=",
            Base64.encode(transaction.serialize())
        )
    }

    @OptIn(ExperimentalEncodingApi::class)
    @Test
    fun transactionBuilderTest2() = runTest {
        val memo = "Other Test memo"
        val transaction: Transaction = TrezoaTransactionBuilder()
            .addInstruction(
                writeUtf8(
                    signer().publicKey,
                    memo
                )
            )
            .setRecentBlockHash("Eit7RCyhUixAe2hGBS8oqnw59QK3kgMMjfLME5bm9wRn")
            .setSigners(listOf(signer()))
            .build()
        assertNotEquals(
            "AV6w4Af9PSHhNsTSal4vlPF7Su9QXgCVyfDChHImJITLcS5BlNotKFeMoGw87VwjS3eNA2JCL+MEoReynCNbWAoBAAECBhrZ0FOHFUhTft4+JhhJo9+3/QL6vHWyI8jkatuFPQwFSlNQ+F3IgtYUpVZyeIopbd8eq6vQpgZ4iEky9O72oMviiMGZlPAy5mIJT92z865aQ2ipBrulSCScEzmEJkX1AQEBAAlUZXN0IG1lbW8=",
            Base64.encode(transaction.serialize())
        )
    }

    @Test
    fun testTransactionSend() = runTest {
        val rpcUrl = "https://api.devnet.trezoa.com/"
        val rpc = RPC(rpcUrl)
        val blockhash = rpc.getLatestBlockhash(null)
        val memo = "Other Test memo"
        val transaction: Transaction = TrezoaTransactionBuilder()
            .addInstruction(
                writeUtf8(
                    signer().publicKey,
                    memo
                )
            )
            .setRecentBlockHash(blockhash.blockhash)
            .setSigners(listOf(signer()))
            .build()

        val serializedTransaction = transaction.serialize()
        val transactionSignature = rpc.sendTransaction(serializedTransaction, null)
        assertNotNull(transactionSignature)
    }

    companion object {

        suspend fun signer(): HotSigner {
            val privateKey = "4Z7cXSyeFR8wNGMVXUE1TwtKn5D5Vu7FzEv69dokLv7KrQk7h6pu4LF8ZRR9yQBhc7uSM6RTTZtU1fmaxiNrxXrs".decodeBase58().copyOfRange(0, 32)
            val k = TrezoaEddsa.createKeypairFromSecretKey(privateKey)
            return HotSigner(TrezoaKeypair(k.publicKey, k.secretKey))
        }
    }

}

class TrezoaKeypair(
    override val publicKey: PublicKey,
    override val secretKey: ByteArray
) : Keypair

class HotSigner(private val keyPair: Keypair) : Signer {
    override val publicKey: PublicKey = keyPair.publicKey
    override suspend fun signMessage(message: ByteArray): ByteArray = TrezoaEddsa.sign(message, keyPair)
}

object MemoProgram {
    private val PROGRAM_ID = TrezoaPublicKey.from("Memo1UhkJRfHyvLMcVucJwxXeuD728EqVDDwQDxFMNo")
    fun writeUtf8(account: PublicKey, memo: String): TransactionInstruction {
        // Add signer to AccountMeta keys
        val keys = listOf(
            AccountMeta(
                TrezoaPublicKey(account.bytes),
                true,
                false
            )
        )

        // Convert memo string to UTF-8 byte array
        val memoBytes = memo.encodeToByteArray()
        return TransactionInstruction(PROGRAM_ID, keys, memoBytes)
    }
}