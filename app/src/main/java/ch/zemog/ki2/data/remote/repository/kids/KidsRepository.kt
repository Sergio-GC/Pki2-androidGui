package ch.zemog.ki2.data.remote.repository.kids

import ch.zemog.ki2.data.models.Kid
import ch.zemog.ki2.data.remote.api.KidsInterface

interface KidsRepository{
    suspend fun GetKids(): Result<List<Kid>>
    suspend fun GetKidById(id: Int): Result<Kid>
    suspend fun DeleteKidById(id: Int): Result<Unit>
    suspend fun CreateKid(kid: Kid): Result<Unit>
    suspend fun UpdateKid(kid: Kid): Result<Unit>
    suspend fun UpdateSiblings(ids: List<Int>): Result<Unit>
}

class KidsRepositoryImpl(
    private val api: KidsInterface
): KidsRepository{
    override suspend fun GetKids(): Result<List<Kid>> {
        return runCatching { api.GetKids() }
    }

    override suspend fun GetKidById(id: Int): Result<Kid> {
        return runCatching { api.GetKidById(id) }
    }

    override suspend fun DeleteKidById(id: Int): Result<Unit> {
        return runCatching { api.DeleteKidById(id) }
    }

    override suspend fun CreateKid(kid: Kid): Result<Unit> {
        return runCatching { api.CreateKid(kid) }
    }

    override suspend fun UpdateKid(kid: Kid): Result<Unit> {
        return runCatching { api.UpdateKid(kid) }
    }

    override suspend fun UpdateSiblings(ids: List<Int>): Result<Unit> {
        return runCatching { api.UpdateSiblings(ids) }
    }
}