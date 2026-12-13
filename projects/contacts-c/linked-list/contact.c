#include <stdio.h>
#include <stdlib.h>
#include <string.h>

//Each contact is a node of the list: there is no maximum number of contacts
typedef struct Contact {
  char first_name[25];
  char last_name[25];
  char phone[15];
  struct Contact *next;
} Contact;

static Contact *head = nullptr; //First contact of the list; NULL when the list is empty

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
//Return the contact at a position, or NULL if there is none
static Contact *contact_at(const int index) {
  if (index < 0) {
    return nullptr;
  }
  Contact *contact = head;
  for (int i = 0; i < index && contact != NULL; i++) {
    contact = contact->next;
  }
  return contact;
}
//Free the memory of every node from this one to the end of the list
static void free_nodes(Contact *contact) {
  while (contact != NULL) {
    Contact *next = contact->next;
    free(contact);
    contact = next;
  }
}

//Find a contact by phone: returns its position or -1
static int search_contact_by_phone(const char *query) {
  int i = 0;
  for (Contact *c = head; c != NULL; c = c->next, i++) {
    if (strcmp(c->phone, query) == 0) {
      return i;
    }
  }
  return -1;
}
//Add a contact at the end of the list
static void add_contact(const char *first_name, const char *last_name,
                        const char *phone) {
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
  Contact *contact = malloc(sizeof *contact);
  if (contact == NULL) {
    printf("Error: Out of memory\n");
    return;
  }
  strcpy_s(contact->first_name, sizeof(contact->first_name), first_name);
  strcpy_s(contact->last_name, sizeof(contact->last_name), last_name);
  strcpy_s(contact->phone, sizeof(contact->phone), phone);
  contact->next = nullptr;
  if (head == NULL) {
    head = contact;
    return;
  }
  Contact *last = head; //Walk to the last node and link the new one after it
  while (last->next != NULL) {
    last = last->next;
  }
  last->next = contact;
}
//Update the contact at an existing position
static void update_contact(const int index, const char *first_name,
                           const char *last_name, const char *phone) {
  Contact *contact = contact_at(index);
  if (contact == NULL) {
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
  strcpy_s(contact->first_name, sizeof(contact->first_name), first_name);
  strcpy_s(contact->last_name, sizeof(contact->last_name), last_name);
  strcpy_s(contact->phone, sizeof(contact->phone), phone);
}
//Delete contacts: unlink the node and free its memory
static void remove_contact(const int index) {
  Contact *contact = contact_at(index);
  if (contact == NULL) {
    printf("Error: Index out of bounds\n");
    return;
  }
  if (index == 0) {
    head = contact->next;
  } else {
    contact_at(index - 1)->next = contact->next;
  }
  free(contact);
}

//Print contacts
static void print_contact(const int index) {
  const Contact *contact = contact_at(index);
  if (contact == NULL) {
    printf("Error: Index out of bounds\n");
    return;
  }
  print_record(contact);
}
//Print all contacts
static void print_all_contacts() {
  for (const Contact *c = head; c != NULL; c = c->next) {
    print_record(c);
  }
}
//Save contacts
static void save_contacts() {
  FILE *file;
  if (fopen_s(&file, "contacts.txt", "w") != 0) {
    printf("Error opening file for writing\n");
    return;
  }
  for (const Contact *c = head; c != NULL; c = c->next) {
    fprintf(file, "%s %s %s\n", c->first_name, c->last_name, c->phone);
  }
  fclose(file);
}
//Search contacts: returns the position of the first match or -1
static int search_contact(const char *query) {
  int i = 0;
  for (const Contact *c = head; c != NULL; c = c->next, i++) {
    if (contact_matches(c, query)) {
      return i;
    }
  }
  return -1;
}
//Add a copy of every matching contact after the header node list.
//If list->next is still NULL afterward, no contact matched.
//The caller must release the copies with free_nodes(list->next).
static void search_contact_range(const char *query, Contact *list) {
  Contact *last = list; //Last node of the result list
  for (const Contact *c = head; c != NULL; c = c->next) {
    if (!contact_matches(c, query)) {
      continue;
    }
    Contact *copy = malloc(sizeof *copy);
    if (copy == NULL) {
      printf("Error: Out of memory\n");
      return;
    }
    *copy = *c;
    copy->next = nullptr;
    last->next = copy;
    last = copy;
  }
}
//Print every contact that matches the search
static void print_contact_range(const char *query) {
  Contact list = {0}; //Header node: the matches start at list.next
  search_contact_range(query, &list);
  if (list.next == NULL) {
    printf("No contacts found\n");
  }
  for (const Contact *c = list.next; c != NULL; c = c->next) {
    print_record(c);
  }
  free_nodes(list.next);
}
//Free the memory of every contact
static void free_contacts() {
  free_nodes(head);
  head = NULL;
}
//Load the contacts from the file
static void load_contacts() {
  FILE *file;
  if (0 != fopen_s(&file, "contacts.txt", "r")) {
    printf("Error opening file for reading\n");
    return;
  }
  free_contacts();
  char first_name[25]; char last_name[25]; char phone[15];
  while (fscanf_s(file, "%24s %24s %14s",
                  first_name, (unsigned)sizeof(first_name),
                  last_name, (unsigned)sizeof(last_name),
                  phone, (unsigned)sizeof(phone)) == 3) {
    add_contact(first_name, last_name, phone);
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
      if (contact_at(index) == NULL) {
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
  // Free the memory of the list
  free_contacts();
  return 0;
}
