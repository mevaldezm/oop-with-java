#include <stdio.h>
#include <stdlib.h>
#include <string.h>

//Cada contacto es un nodo de la lista: no hay un máximo de contactos
struct Contact {
  char first_name[25];
  char last_name[25];
  char phone[15];
  struct Contact *next;
};
struct Contact *head = NULL; //Primer contacto de la lista
int num_elems = 0;           //Cantidad de contactos en la lista

//Devolver el contacto de una posición, o NULL si no existe
struct Contact *contact_at(int index) {
  if (index < 0 || index >= num_elems) {
    return NULL;
  }
  struct Contact *contact = head;
  for (int i = 0; i < index; i++) {
    contact = contact->next;
  }
  return contact;
}
//Agregar un contacto al final de la lista
void add_contact(const char *first_name, const char *last_name, const char *phone) {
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
  struct Contact *contact = malloc(sizeof *contact);
  if (contact == NULL) {
    printf("Error: Out of memory\n");
    return;
  }
  strcpy_s(contact->first_name, sizeof(contact->first_name), first_name);
  strcpy_s(contact->last_name, sizeof(contact->last_name), last_name);
  strcpy_s(contact->phone, sizeof(contact->phone), phone);
  contact->next = NULL;
  if (head == NULL) {
    head = contact;
  } else {
    contact_at(num_elems - 1)->next = contact;
  }
  num_elems++;
}
//Actualizar el contacto de una posición existente
void update_contact(int index, const char *first_name,
                    const char *last_name, const char *phone) {
  struct Contact *contact = contact_at(index);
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
  strcpy_s(contact->first_name, sizeof(contact->first_name), first_name);
  strcpy_s(contact->last_name, sizeof(contact->last_name), last_name);
  strcpy_s(contact->phone, sizeof(contact->phone), phone);
}
//Eliminar contactos: se desenlaza el nodo y se libera su memoria
void remove_contact(int index) {
  struct Contact *contact = contact_at(index);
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
  num_elems--;
}
//Imprimir contactos
void print_contact(int index) {
  struct Contact *contact = contact_at(index);
  if (contact == NULL) {
    printf("Error: Index out of bounds\n");
    return;
  }
  printf("%s %s %s\n", contact->first_name, contact->last_name, contact->phone);
}
//Imprimir todos los contactos
void print_all_contacts() {
  for (struct Contact *c = head; c != NULL; c = c->next) {
    printf("%s %s %s\n", c->first_name, c->last_name, c->phone);
  }
}
//Guardar contactos
void save_contacts() {
  FILE *file;
  if (fopen_s(&file, "contacts.txt", "w") != 0) {
    printf("Error opening file for writing\n");
    return;
  }
  for (struct Contact *c = head; c != NULL; c = c->next) {
    fprintf(file, "%s %s %s\n", c->first_name, c->last_name, c->phone);
  }
  fclose(file);
}
//Buscar contactos
void search_contact(const char *name) {
  for (struct Contact *c = head; c != NULL; c = c->next) {
    if (strcmp(c->first_name, name) == 0 || strcmp(c->last_name, name) == 0) {
      printf("%s %s %s\n", c->first_name, c->last_name, c->phone);
    }
  }
}
//Liberar la memoria de todos los contactos
void free_contacts() {
  while (head != NULL) {
    struct Contact *next = head->next;
    free(head);
    head = next;
  }
  num_elems = 0;
}
//Cargar los contactos desde el archivo
void load_contacts() {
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
//Gestionar los contactos
void manage_contacts() {
  char action[50];
  while (1) {
    printf("Enter action (add, update, remove, search, print, save, load, exit): ");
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
      char name[25];
      printf("Enter first or last name: ");
      scanf_s("%s", name, (unsigned)sizeof(name));
      search_contact(name);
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
  // Carga todos los contactos desde un archivo
  load_contacts();
  // Gestiona los contactos
  manage_contacts();
  // Guarda los contactos
  save_contacts();
  // Libera la memoria de la lista
  free_contacts();
  return 0;
}
