package com.projemanag.firebase

import android.app.Activity
import android.util.Log
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.projemanag.activities.*
import com.projemanag.model.Board
import com.projemanag.model.User
import com.projemanag.utils.Constants

// A custom class where we will add the operation performed for the firestore database.
class FirestoreClass {

    private val mFireStore = FirebaseFirestore.getInstance()
    // It sets up the database connection once, so each function can save or load data by calling mFireStore.

    fun registerUser(activity: SignUpActivity, userInfo: User) {
        // The function that saves a newly signed-up user to the database.

// STANDARD FIREBASE SYNTAX :

        mFireStore.collection(Constants.USERS)
            // Document ID for users fields. Here the document it is the User ID.
            .document(getCurrentUserID())
            // Here the userInfo are Field and the SetOption is set to merge. It is for if we wants to merge
            .set(userInfo, SetOptions.merge())
            .addOnSuccessListener {

                // Here call a function of base activity for transferring the result to it.
                (activity as SignUpActivity).userRegistrationSuccess()
            }
            .addOnFailureListener { e ->
                (activity as? BaseActivity)?.hideProgressDialog()
                Log.e(
                    activity.javaClass.simpleName,
                    "Error writing document",
                    e
                )
            }
    }

    fun loadUserData(activity: Activity, readBoardsList: Boolean = false) {
        // // This function loads the logged-in user's details from the database, such as their name and profile image, so the app can show them.

        mFireStore.collection(Constants.USERS)
            // picks the "users" folder.
            .document(getCurrentUserID())
            // picks this user's entry, the same one saved at sign-up.
            .get()
            // asks Firestore to read that entry.
            .addOnSuccessListener { document ->
                Log.e(activity.javaClass.simpleName, document.toString())

                val loggedInUser = document.toObject(User::class.java)!!
                // This line turns the raw data from the database into a User object that the app can work with easily.

                // Pass the loaded user data back to whichever screen asked for it, and call that screen's own function to handle it.

                when (activity) {
                    is SignInActivity -> {
                        activity.signInSuccess(loggedInUser)
                    }
                    is MainActivity -> {
                        activity.updateNavigationUserDetails(loggedInUser, readBoardsList)
                    }
                    is MyProfileActivity -> {
                        activity.setUserDataInUI(loggedInUser)
                    }
                }
            }
            .addOnFailureListener { e ->
                // This block runs when loading the user's data fails. It closes the loading popup on the screen that asked for the data, then logs the error.

                when (activity) {
                    is SignInActivity -> {
                        (activity as? BaseActivity)?.hideProgressDialog()
                    }
                    is MainActivity -> {
                        activity.hideProgressDialog()
                    }
                    is MyProfileActivity -> {
                        activity.hideProgressDialog()
                    }
                }
                Log.e(
                    activity.javaClass.simpleName,
                    "Error while getting loggedIn user details",
                    e
                )
            }
    }

    fun updateUserProfileData(activity: Activity, userHashMap: HashMap<String, Any>) {
        // It saves changes to the logged-in user's record in the database.

        mFireStore.collection(Constants.USERS) // Collection Name
            .document(getCurrentUserID()) // Document ID
            .update(userHashMap) // A hashmap of fields which are to be updated.
            .addOnSuccessListener {
                Log.e(activity.javaClass.simpleName, "Data updated successfully!")

                when (activity) {
                    // This block runs after the database update succeeds. It tells the screen that asked for the update that the save worked, so the screen can react.

                    is MainActivity -> {
                        activity.tokenUpdateSuccess()
                    }
                    is MyProfileActivity -> {
                        activity.profileUpdateSuccess()
                    }
                }
            }
            .addOnFailureListener { e ->
                // This block runs if the database update fails. It closes the loading popup on the screen that asked for the update, then logs the error.

                when (activity) {
                    is MainActivity -> {
                        activity.hideProgressDialog()
                    }
                    is MyProfileActivity -> {
                        activity.hideProgressDialog()
                    }
                }

                Log.e(
                    activity.javaClass.simpleName,
                    "Error while creating a board.",
                    e
                )
            }
    }

    fun createBoard(activity: CreateBoardActivity, board: Board) {
        // This function saves a new board to the database.

        mFireStore.collection(Constants.BOARDS)
            .document()
            .set(board, SetOptions.merge())
            .addOnSuccessListener {
                Log.e(activity.javaClass.simpleName, "Board created successfully.")

                Toast.makeText(activity, "Board created successfully.", Toast.LENGTH_SHORT).show()

                activity.boardCreatedSuccessfully()
            }
            .addOnFailureListener { e ->
                activity.hideProgressDialog()
                Log.e(
                    activity.javaClass.simpleName,
                    "Error while creating a board.",
                    e
                )
            }
    }

    fun deleteBoard(activity: MainActivity, boardId: String) {
        // This function deletes a board from the database.

        mFireStore.collection(Constants.BOARDS)
            .document(boardId)
            .delete()
            .addOnSuccessListener {
                activity.boardDeletedSuccessfully()
            }
            .addOnFailureListener { e ->
                Log.e("DeleteBoard", "Error deleting board", e)
            }
    }

    fun getBoardsList(activity: MainActivity) {
        // This function loads the list of boards that the logged-in user is part of.

        mFireStore.collection(Constants.BOARDS)

            .whereArrayContains(Constants.ASSIGNED_TO, getCurrentUserID())
            // It keeps only those where the assignedTo list includes the current user's ID. Without this filter, the app would load every board in the database, including other people's private boards.

            .get() // runs the query and returns the matching boards.
            .addOnSuccessListener { document ->

                Log.e(activity.javaClass.simpleName, document.documents.toString())

                val boardsList: ArrayList<Board> = ArrayList()


                for (i in document.documents) {
                    // It takes the raw database results and turns each one into a usable board that the app can display and act on.

                    val board = i.toObject(Board::class.java)!!
                    board.documentId = i.id

                    boardsList.add(board)
                }

                // Here pass the result to the base activity.
                activity.populateBoardsListToUI(boardsList)
            }
            .addOnFailureListener { e ->

                activity.hideProgressDialog()
                Log.e(activity.javaClass.simpleName, "Error while creating a board.", e)
            }
    }

    /**
     * A function to get the Board Details.
     */
    fun getBoardDetails(activity: TaskListActivity, documentId: String) {
        mFireStore.collection(Constants.BOARDS)
            .document(documentId)
            .get()
            .addOnSuccessListener { document ->
                Log.e(activity.javaClass.simpleName, document.toString())

                val board = document.toObject(Board::class.java)!!
                board.documentId = document.id

                // Send the result of board to the base activity.
                activity.boardDetails(board)
            }
            .addOnFailureListener { e ->
                activity.hideProgressDialog()
                Log.e(activity.javaClass.simpleName, "Error while creating a board.", e)
            }
    }

    fun addUpdateTaskList(activity: Activity, board: Board) {
        // This function saves the board's lists (its task lists) to the database. It's used when a list is added, renamed, or changed on a board.

        val taskListHashMap = HashMap<String, Any>()
        taskListHashMap[Constants.TASK_LIST] = board.taskList

        mFireStore.collection(Constants.BOARDS)
            .document(board.documentId)
            .update(taskListHashMap)
            .addOnSuccessListener {
                Log.e(activity.javaClass.simpleName, "TaskList updated successfully.")

                if (activity is TaskListActivity) {
                    // This block runs after the board's lists are saved successfully. It tells the screen that made the change that the save worked, so the screen can update its display.
                    activity.addUpdateTaskListSuccess()

                } else if (activity is CardDetailsActivity) {
                    activity.addUpdateTaskListSuccess()
                }
            }
            .addOnFailureListener { e ->
                if (activity is TaskListActivity) {
                    activity.hideProgressDialog()
                } else if (activity is TaskListActivity) {
                    activity.hideProgressDialog()
                }
                Log.e(activity.javaClass.simpleName, "Error while creating a board.", e)
            }
    }

    fun getAssignedMembersListDetails(activity: Activity, assignedTo: ArrayList<String>) {
        // This function loads the details (name, email, image) of every member assigned to a board, so the Members screen can show them.

        mFireStore.collection(Constants.USERS) // Collection Name
            .whereIn(
                Constants.ID,
                assignedTo
            ) // Here the database field name and the id's of the members.
            .get()
            .addOnSuccessListener { document ->
                Log.e(activity.javaClass.simpleName, document.documents.toString())

                val usersList: ArrayList<User> = ArrayList()

                for (i in document.documents) {
                    // This loop turns each user record into a User object and collects them into a list.
                    val user = i.toObject(User::class.java)!!
                    usersList.add(user)
                }

                if (activity is MembersActivity) {
                    // This block sends the loaded member list to the screen that asked for it.
                    activity.setupMembersList(usersList)

                } else if (activity is TaskListActivity) {
                }
            }
            .addOnFailureListener { e ->
                if (activity is MembersActivity) {
                    activity.hideProgressDialog()
                } else if (activity is TaskListActivity) {
                    activity.hideProgressDialog()
                }
                Log.e(
                    activity.javaClass.simpleName,
                    "Error while creating a board.",
                    e
                )
            }
    }

    fun getMemberDetails(activity: MembersActivity, email: String) {
        // This function finds a user by their email address, so a member can be added to a board from the Add Member popup.

        mFireStore.collection(Constants.USERS)
            // Here we pass the collection name from which we wants the data.

            .whereEqualTo(Constants.EMAIL, email)
            .get()
            .addOnSuccessListener { document ->
                Log.e(activity.javaClass.simpleName, document.documents.toString())

                if (document.documents.size > 0) {
                    // This block decides what happens after the email search, depending on whether a match was found.
                    val user = document.documents[0].toObject(User::class.java)!!
                    activity.memberFound(user)
                    // a function of the Members screen
                } else {
                    activity.hideProgressDialog()
                    activity.showErrorSnackBar("No such member found.")
                }

            }
            .addOnFailureListener { e ->
                activity.hideProgressDialog()
                Log.e(
                    activity.javaClass.simpleName,
                    "Error while getting user details",
                    e
                )
            }
    }

    fun assignMemberToBoard(activity: MembersActivity, board: Board, user: User) {
        // This function saves the board's updated member list to the database, after a new member has been added.
        val assignedToHashMap = HashMap<String, Any>()
        assignedToHashMap[Constants.ASSIGNED_TO] = board.assignedTo

        mFireStore.collection(Constants.BOARDS)
            .document(board.documentId)
            .update(assignedToHashMap)
            .addOnSuccessListener {
                Log.e(activity.javaClass.simpleName, "TaskList updated successfully.")
                activity.memberAddedSuccess()
            }
            .addOnFailureListener { e ->
                activity.hideProgressDialog()
                Log.e(activity.javaClass.simpleName, "Error while creating a board.", e)
            }
    }

    fun getCurrentUserID(): String {
        // This function returns the ID of the logged-in user, or an empty string if nobody is logged in.

        val currentUser = FirebaseAuth.getInstance().currentUser
        // // asks Firebase Authentication who is signed in. It returns the user's account, or null if no one is signed in.

        var currentUserID = ""
        // // A variable to assign the currentUserId if it is not null or else it will be blank.

        if (currentUser != null) {
            currentUserID = currentUser.uid
        }

        return currentUserID
    }

    fun getAllMembersList(activity: MembersActivity) {
        // Not in use.

        mFireStore.collection(Constants.USERS)
            .get()
            .addOnSuccessListener { result ->
                val membersList = ArrayList<User>()
                for (document in result) {
                    val user = document.toObject(User::class.java)
                    membersList.add(user)
                }
                activity.setupMembersList(membersList)
            }
            .addOnFailureListener { e ->
                Log.e("GetMembers", "Error fetching members", e)
                activity.hideProgressDialog()
            }
    }

}