#include <stdio.h>
#include <string.h>
#define MAX_CONTACTS 10

struct Contact {
  char first_name[25];
  char last_name[25];
  char phone[15];
} contacts[MAX_CONTACTS];
int num_elems = 0; //Siguiente posición libre del arreglo
//Agregar un contacto en la siguiente posición libre
void add_contact(const char *first_name, const char *last_name, const char *phone) {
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
  strcpy_s(contacts[num_elems].first_name,
           sizeof(contacts[num_elems].first_name), first_name);
  strcpy_s(contacts[num_elems].last_name,
           sizeof(contacts[num_elems].last_name), last_name);
  strcpy_s(contacts[num_elems].phone,
           sizeof(contacts[num_elems].phone), phone);
  num_elems++;
}
//Actualizar el contacto de una posición existente
void update_contact(int index, const char *first_name,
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
  strcpy_s(contacts[index].first_name, sizeof(contacts[index].first_name), first_name);
  strcpy_s(contacts[index].last_name, sizeof(contacts[index].last_name), last_name);
  strcpy_s(contacts[index].phone, sizeof(contacts[index].phone), phone);
}
//Eliminar contactos
void remove_contact(int index) {
  if (index < 0 || index >= num_elems) {
    printf("Error: Index out of bounds\n");
    return;
  }
  for (int i = index; i < num_elems - 1; i++) {
    contacts[i] = contacts[i + 1];
  }
  num_elems--;
  contacts[num_elems].first_name[0] = '\0'; //La última posición queda libre
}

//Imprimir contactos
void print_contact(int index) {
  if (index < 0 || index >= MAX_CONTACTS) {
    printf("Error: Index out of bounds\n");
    return;
  }
  if (strlen(contacts[index].first_name) == 0) {
    return;
  }
  printf("%s %s %s\n", contacts[index].first_name, contacts[index].last_name, contacts[index].phone);
}

//Imprimir todos los contactos
void print_all_contacts() {
  for (int i = 0; i < MAX_CONTACTS; i++) {
    if (strlen(contacts[i].first_name) == 0) {
      continue;
    }
    print_contact(i);
  }
}
//Guardar contactos
void save_contacts() {
  FILE *file;
  if (fopen_s(&file, "contacts.txt", "w") != 0) {
    printf("Error opening file for writing\n");
    return;
  }
  for (int i = 0; i < num_elems; i++) {
    fprintf(file, "%s %s %s\n", contacts[i].first_name, contacts[i].last_name, contacts[i].phone);
  }
  fclose(file);
}
//Buscar contactos
void search_contact(const char *name) {
  for (int i = 0; i < MAX_CONTACTS; i++) {
    if (strlen(contacts[i].first_name) == 0) {
      continue;
    }
    if (strcmp(contacts[i].first_name, name) == 0 || strcmp(contacts[i].last_name, name) == 0) {
      print_contact(i);
    }
  }
}
//Cargar los contactos desde el archivo
void load_contacts() {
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
  return 0;
}
