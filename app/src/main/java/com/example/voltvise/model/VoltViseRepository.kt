package com.example.voltvise.model

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class VoltViseRepository private constructor(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "VoltVisePrefs"
        private const val KEY_USERS = "users"
        private const val KEY_CURRENT_USER = "current_user"
        private const val KEY_PROJECTS_PREFIX = "projects_"
        private const val KEY_CUSTOM_COMP_PREFIX = "custom_comp_"

        @Volatile
        private var INSTANCE: VoltViseRepository? = null

        fun getInstance(context: Context): VoltViseRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = VoltViseRepository(context)
                INSTANCE = instance
                instance
            }
        }
    }

    // --- JSON Serialization Helpers ---

    private fun componentToJson(c: Component): JSONObject {
        val obj = JSONObject()
        obj.put("id", c.id)
        obj.put("name", c.name)
        obj.put("category", c.category)
        obj.put("minV", c.minV)
        obj.put("maxV", c.maxV)
        obj.put("current", c.current)
        obj.put("qty", c.qty)
        obj.put("description", c.description)
        return obj
    }

    private fun jsonToComponent(obj: JSONObject): Component {
        return Component(
            id = obj.getString("id"),
            name = obj.getString("name"),
            category = obj.getString("category"),
            minV = obj.getDouble("minV"),
            maxV = obj.getDouble("maxV"),
            current = obj.getInt("current"),
            qty = obj.optInt("qty", 1),
            description = obj.optString("description", "")
        )
    }

    private fun powerSourceToJson(p: PowerSource): JSONObject {
        val obj = JSONObject()
        obj.put("voltage", p.voltage)
        obj.put("maxCurrent", p.maxCurrent)
        obj.put("isCustom", p.isCustom)
        return obj
    }

    private fun jsonToPowerSource(obj: JSONObject): PowerSource {
        return PowerSource(
            voltage = obj.getDouble("voltage"),
            maxCurrent = obj.getDouble("maxCurrent"),
            isCustom = obj.optBoolean("isCustom", false)
        )
    }

    private fun projectToJson(p: Project): JSONObject {
        val obj = JSONObject()
        obj.put("id", p.id)
        obj.put("name", p.name)
        obj.put("date", p.date)
        obj.put("powerSource", powerSourceToJson(p.powerSource))
        val compsArray = JSONArray()
        for (c in p.components) {
            compsArray.put(componentToJson(c))
        }
        obj.put("components", compsArray)
        return obj
    }

    private fun jsonToProject(obj: JSONObject): Project {
        val id = obj.getString("id")
        val name = obj.getString("name")
        val date = obj.getString("date")
        val powerSource = jsonToPowerSource(obj.getJSONObject("powerSource"))
        val compsArray = obj.getJSONArray("components")
        val components = mutableListOf<Component>()
        for (i in 0 until compsArray.length()) {
            components.add(jsonToComponent(compsArray.getJSONObject(i)))
        }
        return Project(id, name, date, powerSource, components)
    }

    private fun userToJson(u: User): JSONObject {
        val obj = JSONObject()
        obj.put("username", u.username)
        obj.put("password", u.password)
        obj.put("expertise", u.expertise)
        obj.put("firstName", u.firstName)
        obj.put("middleName", u.middleName)
        obj.put("lastName", u.lastName)
        obj.put("email", u.email)
        return obj
    }

    private fun jsonToUser(obj: JSONObject): User {
        return User(
            username = obj.getString("username"),
            password = obj.optString("password", ""),
            expertise = obj.optString("expertise", "Beginner"),
            firstName = obj.optString("firstName", ""),
            middleName = obj.optString("middleName", ""),
            lastName = obj.optString("lastName", ""),
            email = obj.optString("email", "")
        )
    }

    // --- Core Repository Functions ---

    private fun getUsersMap(): HashMap<String, User> {
        val usersJsonStr = prefs.getString(KEY_USERS, "{}") ?: "{}"
        val usersMap = HashMap<String, User>()
        try {
            val json = JSONObject(usersJsonStr)
            val keys = json.keys()
            while (keys.hasNext()) {
                val username = keys.next()
                usersMap[username] = jsonToUser(json.getJSONObject(username))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return usersMap
    }

    private fun saveUsersMap(usersMap: Map<String, User>) {
        try {
            val json = JSONObject()
            for ((username, user) in usersMap) {
                json.put(username, userToJson(user))
            }
            prefs.edit().putString(KEY_USERS, json.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun registerUser(user: User): Boolean {
        val map = getUsersMap()
        if (map.containsKey(user.username)) {
            return false
        }
        map[user.username] = user
        saveUsersMap(map)
        return true
    }

    fun authenticateUser(username: String, pass: String): User? {
        val map = getUsersMap()
        val user = map[username]
        if (user != null && user.password == pass) {
            return user
        }
        return null
    }

    fun getCurrentUser(): User? {
        val username = prefs.getString(KEY_CURRENT_USER, null) ?: return null
        return getUsersMap()[username]
    }

    fun setCurrentUser(username: String?) {
        prefs.edit().putString(KEY_CURRENT_USER, username).apply()
    }

    fun updateUserExpertise(username: String, expertise: String) {
        val map = getUsersMap()
        val user = map[username] ?: return
        val updatedUser = user.copy(expertise = expertise)
        map[username] = updatedUser
        saveUsersMap(map)
    }

    // --- Projects persistence ---

    fun getUserProjects(username: String): List<Project> {
        val projectsStr = prefs.getString(KEY_PROJECTS_PREFIX + username, "[]") ?: "[]"
        val list = mutableListOf<Project>()
        try {
            val array = JSONArray(projectsStr)
            for (i in 0 until array.length()) {
                list.add(jsonToProject(array.getJSONObject(i)))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun saveUserProjects(username: String, projects: List<Project>) {
        try {
            val array = JSONArray()
            for (proj in projects) {
                array.put(projectToJson(proj))
            }
            prefs.edit().putString(KEY_PROJECTS_PREFIX + username, array.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- Custom Components Spec persistence ---

    fun getUserCustomComponents(username: String): List<Component> {
        val compStr = prefs.getString(KEY_CUSTOM_COMP_PREFIX + username, "[]") ?: "[]"
        val list = mutableListOf<Component>()
        try {
            val array = JSONArray(compStr)
            for (i in 0 until array.length()) {
                list.add(jsonToComponent(array.getJSONObject(i)))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun saveUserCustomComponents(username: String, components: List<Component>) {
        try {
            val array = JSONArray()
            for (comp in components) {
                array.put(componentToJson(comp))
            }
            prefs.edit().putString(KEY_CUSTOM_COMP_PREFIX + username, array.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
