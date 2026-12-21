package com.sportmate.android.data.dto

import com.sportmate.android.data.mapper.toDto
import com.sportmate.android.data.remote.AccountApiService
import com.sportmate.android.domain.model.PasswordChangeBo
import com.sportmate.android.domain.model.ProfileUpdateBo
import com.sportmate.android.domain.model.ResidenceUpdateBo
import com.sportmate.android.ui.profile.ProfileTestFixtures.CURRENT_PASSWORD
import com.sportmate.android.ui.profile.ProfileTestFixtures.NEW_PASSWORD
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.http.PATCH
import retrofit2.http.POST

class AccountContractTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun patchOnlySerializesChangedTopLevelFields() {
        val body = json.encodeToString(UpdateUserProfileRequestDto.serializer(), ProfileUpdateBo(firstName = "Alex").toDto())
        assertEquals(json.parseToJsonElement("""{"firstName":"Alex"}"""), json.parseToJsonElement(body))
    }

    @Test
    fun residenceReplacesPreviousSelectionWithOptionalLocalityAndPostal() {
        val request = ProfileUpdateBo(residence = ResidenceUpdateBo(123L)).toDto()
        val body = json.encodeToString(UpdateUserProfileRequestDto.serializer(), request)
        assertEquals(json.parseToJsonElement("""{"residence":{"municipalityId":123}}"""), json.parseToJsonElement(body))
        val nullable = json.decodeFromString<UpdateUserProfileRequestDto>("""{"firstName":null,"lastName":null,"residence":{"municipalityId":123,"localityId":null,"postalCode":null}}""")
        assertEquals(123L, nullable.residence?.municipalityId)
        assertNull(nullable.firstName)
        assertNull(nullable.residence?.localityId)
        assertNull(nullable.residence?.postalCode)
    }

    @Test(expected = SerializationException::class)
    fun residenceRejectsMissingMunicipality() {
        json.decodeFromString<UpdateUserProfileRequestDto>("""{"residence":{"localityId":123}}""")
    }

    @Test(expected = SerializationException::class)
    fun residenceRejectsNullMunicipality() {
        json.decodeFromString<UserResidenceRequestDto>("""{"municipalityId":null}""")
    }

    @Test
    fun credentialPayloadsUseExactBackendFieldNames() {
        val password = PasswordChangeBo(CURRENT_PASSWORD, NEW_PASSWORD, NEW_PASSWORD).toDto()
        val encoded = json.encodeToString(ChangePasswordRequestDto.serializer(), password)
        assertEquals(setOf("currentPassword", "newPassword", "newPasswordConfirmation"), json.parseToJsonElement(encoded).jsonObject.keys)
        val deletion = json.encodeToString(DeleteAccountRequestDto.serializer(), DeleteAccountRequestDto(CURRENT_PASSWORD))
        assertEquals(setOf("currentPassword"), json.parseToJsonElement(deletion).jsonObject.keys)
    }

    @Test(expected = SerializationException::class)
    fun changePasswordRejectsMissingConfirmation() {
        json.decodeFromString<ChangePasswordRequestDto>("""{"currentPassword":"Demo123!","newPassword":"Other123!"}""")
    }

    @Test(expected = SerializationException::class)
    fun deletionRejectsNullPassword() {
        json.decodeFromString<DeleteAccountRequestDto>("""{"currentPassword":null}""")
    }

    @Test
    fun accountHttpMethodsAndRoutesMatchOpenApi() {
        val methods = AccountApiService::class.java.methods.associateBy { it.name }
        assertEquals("api/v1/users/me", methods.getValue("updateProfile").getAnnotation(PATCH::class.java)?.value)
        assertEquals("api/v1/users/me/change-password", methods.getValue("changePassword").getAnnotation(POST::class.java)?.value)
        assertEquals("api/v1/users/me/deletion", methods.getValue("deleteAccount").getAnnotation(POST::class.java)?.value)
    }
}
