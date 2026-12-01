# Contact Management System - Terminal Version.

## 1. Back option
Type `back` at **any** prompt (menu or input field) to go one step back.
Every sub-menu also has `0. Back`.
- Inside a form (Add / Update / Import ...): `back` cancels it, nothing is saved.
- Inside a sub-menu: `back` returns to the Home page.
- On the Home page: `back` logs out to the Welcome screen.


## 2. Comparison with a Real-Life School Contact Management System

Our Contact Management System is inspired by a real-life School Contact Management System.

In a school, administrators need to manage contact information of students, teachers and guardians. Our project provides similar facilities using Java.

1. Contact Storage: 

In a real school, student and teacher contact information is stored. Similarly, our project allows users to add and save contact information.

2. Contact Searching: 

School administrators need to find contact information quickly. Our project provides a search option to find specific contacts.

3. Contact Updating:  

When a student's phone number or address changes, school records need to be updated. Our project provides an update option.

4. Contact Deletion:

Old or unnecessary contact records may need to be removed. Our project provides a delete option.

5. Favorite Contacts:

Schools may need quick access to important contacts. Our project allows users to mark important contacts as favorites.

6. Contact Categories:  

Schools organize information according to students, teachers and guardians. Our project uses contact categories to organize contacts.

7. Trash Management:

Deleted records may need to be accessed again. Our project provides a Trash feature to manage deleted contacts.

8. Backup and Restore:

Schools need backup copies of important records. Our project provides backup and restore facilities to protect contact information.

### Benefits in a School Environment 

1. Easy management of student and teacher contact information.
2. Quick access to important phone numbers and email addresses.
3. Better organization of contacts.
4. Easy searching, updating and deleting of records.
5. Backup of important contact information.
6. Efficient storage and management of contact records.

 ### Conclusion

Our Contact Management System demonstrates a practical application of Java in a school environment. It helps users store, search, update, organize and manage contact information efficiently.

## 3. Notes
1 Old contact files (8 fields) still load; new files use 11 fields.
2 Update screen: press Enter to keep a value, type `-` to clear an optional field.
3 CSV export file is created next to the program: `contacts_export_<phone>.csv`.
4 Data folder: `data/` (users, contacts, trash).

## 4. Run
```
javac *.java
java Main
```
