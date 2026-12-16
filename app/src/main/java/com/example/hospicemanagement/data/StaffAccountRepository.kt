package com.example.hospicemanagement.data

import com.example.hospicemanagement.util.OfflineSampleAuth
import com.example.hospicemanagement.util.StaffPasswordHasher
import com.example.hospicemanagement.util.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StaffAccountRepository(private val dao: StaffAccountDao) {
    val accounts = dao.observeAll()

    suspend fun ensureSampleAccounts() {
        OfflineSampleAuth.sampleAccounts.forEach { sample ->
            if (dao.findByUsername(sample.username) == null) {
                val credentials = withContext(Dispatchers.Default) { StaffPasswordHasher.create(sample.password) }
                val now = System.currentTimeMillis()
                dao.insert(StaffAccount(staffIdentifier = sample.staffIdentifier, displayName = sample.displayName,
                    username = sample.username, passwordSalt = credentials.salt, passwordHash = credentials.hash,
                    role = sample.role.name, isActive = true, createdAt = now, updatedAt = now))
            }
        }
    }

    suspend fun authenticate(username: String, password: String): UserRole? {
        val account = dao.findByUsername(username.trim().lowercase()) ?: return null
        if (!account.isActive) return null
        val passwordMatches = withContext(Dispatchers.Default) { StaffPasswordHasher.matches(password, account.passwordSalt, account.passwordHash) }
        if (!passwordMatches) return null
        return runCatching { UserRole.valueOf(account.role) }.getOrNull()
    }

    suspend fun add(staffId: String, name: String, username: String, password: String, role: UserRole): String? {
        val id = staffId.trim().uppercase(); val display = name.trim(); val user = username.trim().lowercase()
        if (!valid(id, display, user) || password.length < 8) return "Check the staff ID, name, username, and password (at least 8 characters)."
        if (dao.findByStaffIdentifier(id) != null || dao.findByUsername(user) != null) return "That staff ID or username is already in use."
        val credentials = withContext(Dispatchers.Default) { StaffPasswordHasher.create(password) }; val now = System.currentTimeMillis()
        val result = dao.insert(StaffAccount(staffIdentifier = id, displayName = display, username = user,
            passwordSalt = credentials.salt, passwordHash = credentials.hash, role = role.name,
            isActive = true, createdAt = now, updatedAt = now))
        return if (result == -1L) "That staff ID or username is already in use." else null
    }

    suspend fun update(accountId: Int, staffId: String, name: String, username: String, password: String,
        role: UserRole, currentUsername: String?): String? {
        val old = dao.findById(accountId) ?: return "Staff account not found."
        if (old.username == currentUsername) return "Sign in as another administrator before editing this account."
        val id = staffId.trim().uppercase(); val display = name.trim(); val user = username.trim().lowercase()
        if (!valid(id, display, user) || (password.isNotEmpty() && password.length < 8)) return "Check the staff ID, name, username, and password length."
        val duplicateId = dao.findByStaffIdentifier(id); val duplicateUser = dao.findByUsername(user)
        if ((duplicateId != null && duplicateId.id != accountId) || (duplicateUser != null && duplicateUser.id != accountId)) return "That staff ID or username is already in use."
        if (old.role == UserRole.ADMIN.name && role != UserRole.ADMIN && old.isActive && dao.countOtherActiveAdmins(accountId) == 0) return "Keep at least one active administrator account."
        val credentials = if (password.isEmpty()) null else withContext(Dispatchers.Default) { StaffPasswordHasher.create(password) }
        val changed = dao.update(old.copy(staffIdentifier = id, displayName = display, username = user,
            passwordSalt = credentials?.salt ?: old.passwordSalt, passwordHash = credentials?.hash ?: old.passwordHash,
            role = role.name, updatedAt = System.currentTimeMillis()))
        return if (changed == 1) null else "The staff account was not updated."
    }

    suspend fun setActive(accountId: Int, active: Boolean, currentUsername: String?): String? {
        val old = dao.findById(accountId) ?: return "Staff account not found."
        if (old.username == currentUsername) return "You cannot deactivate the account you are using."
        if (!active && old.role == UserRole.ADMIN.name && old.isActive && dao.countOtherActiveAdmins(accountId) == 0) return "Keep at least one active administrator account."
        return if (dao.update(old.copy(isActive = active, updatedAt = System.currentTimeMillis())) == 1) null else "The staff account was not updated."
    }

    private fun valid(id: String, name: String, username: String) =
        id.matches(Regex("[A-Z0-9-]{3,20}")) && name.length in 2..80 && username.matches(Regex("[a-z0-9._@+-]{3,80}"))
}

