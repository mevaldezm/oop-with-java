#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#define MAX_CONTACTS 1000
#define MIN_RANGE 50

typedef struct {
  char first_name[25];
  char last_name[25];
  char phone[15];
} Contact;

static Contact contacts[MAX_CONTACTS];
static int num_elems = 0; //Next free position in the array

//Tells whether the contact matches the first name, last name or phone searched for
static int contact_matches(const Contact *contact, const char *query) {
  return strcmp(contact->first_name, query) == 0
      || strcmp(contact->last_name, query) == 0
      || strcmp(contact->phone, query) == 0;
}
//Print the data of one contact
static void print_record(const Contact *contact) {
  printf("%s %s %s\n", contact->first_name, contact->last_name, contact->phone);
}

//Find a contact by phone: returns its position or -1
static int search_contact_by_phone(const char *query) {
  for (int i = 0; i < num_elems; i++) {
    if (strcmp(contacts[i].phone, query) == 0) {
      return i;
    }
  }
  return -1;
}
//Add a contact at the next free position
static void add_contact(const char *first_name, const char *last_name,
                        const char *phone) {
  if (num_elems >= MAX_CONTACTS) {
    printf("Error: Contact list is full\n");
    return;
  }
  if (strlen(first_name) > 24) {
    printf("Error: First name is too long\n");
    return;
  }
  if (strlen(last_name) > 24) {
    printf("Error: Last name is too long\n");
    return;
  }
  if (strlen(phone) > 14) {
    printf("Error: Phone number is too long\n");
    return;
  }

  if (search_contact_by_phone(phone) >= 0) {
    printf("Error: Phone number %s already exists\n", phone);
    return;
  }
  strcpy_s(contacts[num_elems].first_name,
           sizeof(contacts[num_elems].first_name), first_name);
  strcpy_s(contacts[num_elems].last_name,
           sizeof(contacts[num_elems].last_name), last_name);
  strcpy_s(contacts[num_elems].phone,
           sizeof(contacts[num_elems].phone), phone);
  num_elems++;
}
//Update the contact at an existing position
static void update_contact(const int index, const char *first_name,
                           const char *last_name, const char *phone) {
  if (index < 0 || index >= num_elems) {
    printf("Error: Index out of bounds\n");
    return;
  }
  if (strlen(first_name) > 24) {
    printf("Error: First name is too long\n");
    return;
  }
  if (strlen(last_name) > 24) {
    printf("Error: Last name is too long\n");
    return;
  }
  if (strlen(phone) > 14) {
    printf("Error: Phone number is too long\n");
    return;
  }
  const int owner = search_contact_by_phone(phone);
  if (owner >= 0 && owner != index) {
    printf("Error: Phone number %s already exists\n", phone);
    return;
  }
  strcpy_s(contacts[index].first_name, sizeof(contacts[index].first_name), first_name);
  strcpy_s(contacts[index].last_name, sizeof(contacts[index].last_name), last_name);
  strcpy_s(contacts[index].phone, sizeof(contacts[index].phone), phone);
}
//Delete contacts
static void remove_contact(const int index) {
  if (index < 0 || index >= num_elems) {
    printf("Error: Index out of bounds\n");
    return;
  }
  for (int i = index; i < num_elems - 1; i++) {
    contacts[i] = contacts[i + 1];
  }
  num_elems--;
  contacts[num_elems].first_name[0] = '\0'; //The last position becomes free
}

//Print contacts
static void print_contact(const int index) {
  if (index < 0 || index >= MAX_CONTACTS) {
    printf("Error: Index out of bounds\n");
    return;
  }
  if (strlen(contacts[index].first_name) == 0) {
    return;
  }
  print_record(&contacts[index]);
}
//Print all contacts
static void print_all_contacts() {
  for (int i = 0; i < MAX_CONTACTS; i++) {
    if (strlen(contacts[i].first_name) == 0) {
      continue;
    }
    print_contact(i);
  }
}
//Save contacts
static void save_contacts() {
  FILE *file;
  if (fopen_s(&file, "contacts.txt", "w") != 0) {
    printf("Error opening file for writing\n");
    return;
  }
  for (int i = 0; i < num_elems; i++) {
    fprintf(file, "%s %s %s\n", contacts[i].first_name,
            contacts[i].last_name, contacts[i].phone);
  }
  fclose(file);
}
//Search contacts: returns the position of the first match or -1
static int search_contact(const char *query) {
  for (int i = 0; i < num_elems; i++) {
    if (contact_matches(&contacts[i], query)) {
      return i;
    }
  }
  return -1;
}
//Returns a new array with the matching contacts, and in *count how many there are.
//The array starts with MIN_RANGE places and doubles when it fills up.
//The caller must release it with free().
static Contact *search_contact_range(const char *query, int *count) {
  int capacity = MIN_RANGE > 0 ? MIN_RANGE : 1;
  Contact *query_set = malloc(capacity * sizeof(Contact));
  *count = 0;
  if (query_set == NULL) {
    return nullptr;
  }
  for (int i = 0; i < num_elems; i++) {
    if (!contact_matches(&contacts[i], query)) {
      continue;
    }
    if (*count == capacity) { //The array is full: double its capacity
      capacity *= 2;
      Contact *bigger = realloc(query_set, capacity * sizeof(Contact));
      if (bigger == NULL) {
        free(query_set);
        *count = 0;
        return nullptr;
      }
      query_set = bigger;
    }
    query_set[(*count)++] = contacts[i];
  }
  return query_set;
}
//Print every contact that matches the search
static void print_contact_range(const char *query) {
  int count;
  Contact *query_set = search_contact_range(query, &count);
  if (query_set == NULL) {
    printf("Error: Out of memory\n");
    return;
  }
  if (count == 0) {
    printf("No contacts found\n");
  }
  for (int i = 0; i < count; i++) {
    print_record(&query_set[i]);
  }
  free(query_set);
}
//Load the contacts from the file
static void load_contacts() {
  FILE *file;
  if (0 != fopen_s(&file, "contacts.txt", "r")) {
    printf("Error opening file for reading\n");
    return;
  }
  num_elems = 0;
  for (int i = 0; i < MAX_CONTACTS; i++) {
    int read = fscanf_s(file, "%24s %24s %14s",
        contacts[i].first_name, (unsigned)sizeof(contacts[i].first_name),
        contacts[i].last_name, (unsigned)sizeof(contacts[i].last_name),
        contacts[i].phone, (unsigned)sizeof(contacts[i].phone));
    if (read == (-1)) {
      break;
    }
    num_elems++;
  }
  fclose(file);
}
//Manage the contacts
static void manage_contacts() {
  char action[50];
  while (1) {
    printf("Actions: add, update, remove, search, find, phone,\n");
    printf("         print, save, load, exit\n");
    printf("Enter action: ");
    scanf_s("%s", action, (unsigned)sizeof(action));
    if (strcmp(action, "add") == 0) {
      char first_name[25]; char last_name[25]; char phone[15];
      printf("Enter first name: ");
      scanf_s("%s", first_name, (unsigned)sizeof(first_name));
      printf("Enter last name: ");
      scanf_s("%s", last_name, (unsigned)sizeof(last_name));
      printf("Enter phone: ");
      scanf_s("%s", phone, (unsigned)sizeof(phone));

      add_contact(first_name, last_name, phone);
    } else if (strcmp(action, "update") == 0) {
      int index; char first_name[25]; char last_name[25]; char phone[15];
      printf("Enter index: "); scanf_s("%d", &index);
      if (index < 0 || index >= num_elems) {
        printf("Error: Index out of bounds\n");
        continue;
      }
      printf("Enter first name: ");
      scanf_s("%s", first_name, (unsigned)sizeof(first_name));
      printf("Enter last name: ");
      scanf_s("%s", last_name, (unsigned)sizeof(last_name));
      printf("Enter phone: ");
      scanf_s("%s", phone, (unsigned)sizeof(phone));
      update_contact(index, first_name, last_name, phone);
    } else if (strcmp(action, "remove") == 0) {
      int index; printf("Enter index: "); scanf_s("%d", &index);
      remove_contact(index);
    } else if (strcmp(action, "search") == 0) {
      char query[25];
      printf("Enter phone, first or last name: ");
      scanf_s("%s", query, (unsigned)sizeof(query));
      print_contact_range(query);
    } else if (strcmp(action, "find") == 0) {
      char query[25];
      printf("Enter phone, first or last name: ");
      scanf_s("%s", query, (unsigned)sizeof(query));
      int index = search_contact(query);
      if (index < 0) {
        printf("Contact not found\n");
      } else {
        printf("%d: ", index);
        print_contact(index);
      }
    } else if (strcmp(action, "phone") == 0) {
      char phone[15];
      printf("Enter phone: ");
      scanf_s("%s", phone, (unsigned)sizeof(phone));
      const int index = search_contact_by_phone(phone);
      if (index < 0) {
        printf("Contact not found\n");
      } else {
        printf("%d: ", index);
        print_contact(index);
      }
    } else if (strcmp(action, "print") == 0) {
      print_all_contacts();
    } else if (strcmp(action, "save") == 0) {
      save_contacts();
    } else if (strcmp(action, "load") == 0) {
      load_contacts();
    } else if (strcmp(action, "exit") == 0) {
      break;
    }
  }
}
int main() {
  // Load all contacts from a file
  load_contacts();
  // Manage the contacts
  manage_contacts();
  // Save the contacts
  save_contacts();
  return 0;
}
