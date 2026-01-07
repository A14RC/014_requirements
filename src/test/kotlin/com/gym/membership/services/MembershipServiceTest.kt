package com.gym.membership.services

import com.gym.membership.entities.Client
import com.gym.membership.entities.Membership
import com.gym.membership.entities.MembershipStatus
import com.gym.membership.entities.MembershipType
import com.gym.membership.repositories.MembershipRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.Mockito
import java.math.BigDecimal
import java.time.LocalDate
import java.util.Optional

class MembershipServiceTest {

    private lateinit var membershipRepositoryMock: MembershipRepository
    private lateinit var clientServiceMock: ClientService
    private lateinit var membershipTypeServiceMock: MembershipTypeService
    private lateinit var auditServiceMock: AuditService

    private lateinit var membershipService: MembershipService

    @BeforeEach
    fun init() {
        membershipRepositoryMock = mock(MembershipRepository::class.java)
        clientServiceMock = mock(ClientService::class.java)
        membershipTypeServiceMock = mock(MembershipTypeService::class.java)
        auditServiceMock = mock(AuditService::class.java)

        membershipService = MembershipService(
            membershipRepository = membershipRepositoryMock,
            clientService = clientServiceMock,
            membershipTypeService = membershipTypeServiceMock,
            auditService = auditServiceMock
        )
    }

    // TEST 1: HAPPY PATH (CREATE)
    @Test
    fun `SHOULD return a membership GIVEN a valid client id and type id`() {
        val clientId = 1L
        val typeId = 1L

        val mockClient = Client(1L, "Juan", "Perez", "juan@test.com", "123", emptyList())
        val mockType = MembershipType(1L, "GOLD", BigDecimal(50), 30, true)

        val membershipToSave = Membership(
            client = mockClient,
            membershipType = mockType,
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusDays(30),
            status = MembershipStatus.ACTIVE
        )

        // Simulamos que al guardar se le asigna el ID 100
        val savedMembership = membershipToSave.copy(id = 100L)

        `when`(membershipRepositoryMock.existsByClientIdAndStatus(clientId, MembershipStatus.ACTIVE))
            .thenReturn(false)

        `when`(clientServiceMock.getClientById(clientId))
            .thenReturn(mockClient)

        `when`(membershipTypeServiceMock.getTypeById(typeId))
            .thenReturn(mockType)

        // Usamos safeAny() para evitar el NPE en el save
        `when`(membershipRepositoryMock.save(safeAny(Membership::class.java)))
            .thenReturn(savedMembership)

        val response = membershipService.createMembership(clientId, typeId)

        assertEquals(savedMembership.id, response.id)
        assertEquals(MembershipStatus.ACTIVE, response.status)

        // SOLUCIÓN AL ERROR: Usamos VALORES REALES en lugar de matchers.
        // Mockito acepta valores crudos y null directos sin quejarse.
        verify(auditServiceMock).logAction(
            "Membership",           // entityName exacto
            100L,                   // ID exacto (que devuelve el mock)
            "CREATE",               // Acción exacta
            null,                   // oldValue (es null porque es nuevo)
            "ACTIVE",               // newValue exacto
            "Initial subscription"  // Razón exacta (definida en el servicio)
        )
    }

    // TEST 2: ERROR ALREADY ACTIVE
    @Test
    fun `SHOULD throw IllegalStateException GIVEN client already has active membership`() {
        val clientId = 1L
        val typeId = 1L

        `when`(membershipRepositoryMock.existsByClientIdAndStatus(clientId, MembershipStatus.ACTIVE))
            .thenReturn(true)

        assertThrows<IllegalStateException> {
            membershipService.createMembership(clientId, typeId)
        }
    }

    // TEST 3: ERROR INACTIVE TYPE
    @Test
    fun `SHOULD throw IllegalStateException GIVEN an inactive membership type`() {
        val clientId = 1L
        val typeId = 1L

        val mockClient = Client(1L, "Juan", "Perez", "juan@test.com", "123")
        val inactiveType = MembershipType(1L, "OLD", BigDecimal(50), 30, false)

        `when`(membershipRepositoryMock.existsByClientIdAndStatus(clientId, MembershipStatus.ACTIVE))
            .thenReturn(false)

        `when`(clientServiceMock.getClientById(clientId))
            .thenReturn(mockClient)

        `when`(membershipTypeServiceMock.getTypeById(typeId))
            .thenReturn(inactiveType)

        assertThrows<IllegalStateException> {
            membershipService.createMembership(clientId, typeId)
        }
    }

    // TEST 4: REPORT EXPIRING
    @Test
    fun `SHOULD return a list of memberships GIVEN a days range`() {
        val days = 7L
        val mockList = listOf(
            Membership(1L, Client(1L,"a","b","c","d"), MembershipType(1L,"A",BigDecimal(10),30), LocalDate.now(), LocalDate.now(), MembershipStatus.ACTIVE)
        )

        // Usamos safeAny() para las fechas y el status
        `when`(membershipRepositoryMock.findByStatusAndEndDateBetween(safeAny(MembershipStatus::class.java), safeAny(LocalDate::class.java), safeAny(LocalDate::class.java)))
            .thenReturn(mockList)

        val response = membershipService.getExpiringMemberships(days)

        assertEquals(1, response.size)
    }

    // TEST 5: UPDATE STATUS & AUDIT
    @Test
    fun `SHOULD update status and audit GIVEN a valid membership id`() {
        val membershipId = 1L
        val newStatus = MembershipStatus.CANCELLED
        val reason = "User Request"

        val oldMembership = Membership(
            id = 1L,
            client = Client(1L,"a","b","c","d"),
            membershipType = MembershipType(1L,"A",BigDecimal(10),30),
            startDate = LocalDate.now(),
            endDate = LocalDate.now(),
            status = MembershipStatus.ACTIVE
        )

        `when`(membershipRepositoryMock.findById(membershipId))
            .thenReturn(Optional.of(oldMembership))

        `when`(membershipRepositoryMock.save(safeAny(Membership::class.java)))
            .thenAnswer { it.arguments[0] }

        val response = membershipService.updateStatus(membershipId, newStatus, reason)

        assertEquals(MembershipStatus.CANCELLED, response.status)

        // SOLUCIÓN AL ERROR: Verificamos con valores exactos
        verify(auditServiceMock).logAction(
            "Membership",
            1L,
            "STATUS_CHANGE",
            "ACTIVE",
            "CANCELLED",
            "User Request"
        )
    }

    // --- HELPER PARA MOCKITO + KOTLIN ---
    // Esta función engaña a Kotlin devolviendo null pero casteado al tipo T,
    // mientras registra el matcher en Mockito. Evita el NullPointerException.
    private fun <T> safeAny(type: Class<T>): T {
        Mockito.any(type)
        return null as T
    }
}