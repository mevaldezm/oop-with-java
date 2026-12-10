// Book, section 1: linked list in C with a global head.
// Run: gcc -std=c11 -Wall -o list.exe linked-list-global.c && list.exe
#include <stdio.h>
#include <stdlib.h>

struct Node {
  int data;
  struct Node *next;
};
struct Node *head = NULL;

//Agregar un nodo al inicio de la lista
void add_node(int data) {
  struct Node *new_node = malloc(sizeof *new_node);
  if (new_node == NULL) {
    printf("Error: Out of memory\n");
    return;
  }
  new_node->data = data;
  new_node->next = head;
  head = new_node;
}
//Buscar el nodo que contiene un dato
struct Node *search_node(int data) {
  struct Node *temp = head;
  while (temp != NULL && temp->data != data) {
    temp = temp->next;
  }
  return temp;
}
//Actualizar el dato de un nodo
void update_node(int old_data, int new_data) {
  struct Node *node = search_node(old_data);
  if (node == NULL) {
    printf("Node not found\n");
    return;
  }
  node->data = new_data;
}
//Eliminar un nodo
void delete_node(int data) {
  struct Node *temp = head;
  struct Node *prev = NULL;
  while (temp != NULL && temp->data != data) {
    prev = temp;
    temp = temp->next;
  }
  if (temp == NULL) {
    printf("Node not found\n");
    return;
  }
  if (prev == NULL) {
    head = temp->next;
  } else {
    prev->next = temp->next;
  }
  free(temp);
}
//Imprimir la lista
void print_list() {
  struct Node *temp = head;
  while (temp != NULL) {
    printf("%d ", temp->data);
    temp = temp->next;
  }
  printf("\n");
}
//Liberar la memoria de todos los nodos
void free_list() {
  while (head != NULL) {
    struct Node *next = head->next;
    free(head);
    head = next;
  }
}
int main() {
  add_node(1);
  add_node(2);
  add_node(3);
  print_list();
  update_node(3, 30);
  print_list();
  delete_node(2);
  print_list();
  if (search_node(1) != NULL) {
    printf("1 is in the list\n");
  }
  free_list();
  return 0;
}
