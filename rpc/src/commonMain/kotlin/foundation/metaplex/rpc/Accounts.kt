package foundation.trezoaplex.rpc

import foundation.trezoaplex.amount.SolAmount
import foundation.trezoaplex.rpc.serializers.AnchorAccountSerializer
import foundation.trezoaplex.rpc.serializers.BorshAsBase64JsonArraySerializer
import foundation.trezoaplex.rpc.serializers.PublicKeyAsStringSerializer
import foundation.trezoaplex.rpc.serializers.SolAmountSerializer
import foundation.trezoaplex.rpc.serializers.TrezoaResponseSerializer
import foundation.trezoaplex.trezoapublickeys.PublicKey
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable

/**
 * Represents a hierarchy of classes and functions related to Trezoa accounts and serialization.
 */
sealed class AccountHeader {
    /**
     * Indicates whether the account is executable. (Program)
     */
    abstract val executable: Boolean

    /**
     * The owner of the account as a public key.
     */
    abstract val owner: PublicKey

    /**
     * The balance of the account in Trezoa lamports.
     */
    abstract val lamports: SolAmount

    /**
     * The epoch at which rent for the account was calculated, or null if not applicable.
     */
    abstract val rentEpoch: Long?
}

/**
 * Represents a generic account with data of type [T].
 *
 * @param executable Indicates whether the account is executable.
 * @param owner The owner of the account as a public key.
 * @param lamports The balance of the account in Trezoa lamports.
 * @param rentEpoch The epoch at which rent for the account was calculated.
 * @param data The account data of type [T].
 */
@Serializable
data class Account<T>(
    override val executable: Boolean,
    @Serializable(with = PublicKeyAsStringSerializer::class) override val owner: PublicKey,
    @Serializable(with = SolAmountSerializer::class) override val lamports: SolAmount,
    override val rentEpoch: Long,
    val data: T
) : AccountHeader()

/**
 * Creates a Trezoa account serializer for the specified data type [A].
 *
 * @param serializer The Kotlin serializer for data type [A].
 * @return An account serializer for the specified data type [A].
 */
@OptIn(ExperimentalSerializationApi::class)
fun <A> TrezoaAccountSerializer(serializer: KSerializer<A>) =
    AccountInfoSerializer(
        BorshAsBase64JsonArraySerializer(
            AnchorAccountSerializer(serializer.descriptor.serialName, serializer)
        )
    )

/**
 * Creates an account info serializer for the specified data type [D].
 *
 * @param serializer The Kotlin serializer for data type [D].
 * @return An account info serializer for the specified data type [D].
 */
fun <D> AccountInfoSerializer(serializer: KSerializer<D>) =
    TrezoaResponseSerializer(Account.serializer(serializer))

/**
 * Creates a Trezoa account serializer for the specified data type [A].
 *
 * @return An account serializer for the specified data type [A].
 */
inline fun <reified A> TrezoaAccountSerializer() =
    AccountInfoSerializer<A?>(BorshAsBase64JsonArraySerializer(AnchorAccountSerializer()))
