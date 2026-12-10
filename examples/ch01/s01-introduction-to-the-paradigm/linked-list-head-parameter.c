// Book, section 1: the same linked list, with head declared in main and passed to the functions.
// Run: gcc -std=c11 -Wall -o list.exe linked-list-head-parameter.c && list.exe
#include <stdio.h>
#include <stdlib.h>
struct Node {
  int data;
  struct Node *next;
};
//Las funciones que cambian la lista reciben la dirección de head (struct Node **)
void add_node(struct Node **head, int data) {
  struct Node *new_node = malloc(sizeof *new_node);
  if (new_node == NULL) {
    printf("Error: Out of memory\n");
    return;
  }
  new_node->data = data;
  new_node->next = *head;
  *head = new_node;
}
//Las que solo la recorren reciben una copia de head (struct Node *)
struct Node *search_node(struct Node *head, int data) {
  while (head != NULL && head->data != data) {
    head = head->next;
  }
  return head;
}
void update_node(struct Node *head, int old_data, int new_data) {
  struct Node *node = search_node(head, old_data);
  if (node == NULL) {
    printf("Node not found\n");
    return;
  }
  node->data = new_data;
}
void delete_node(struct Node **head, int data) {
  struct Node *temp = *head;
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
    *head = temp->next;
  } else {
    prev->next = temp->next;
  }
  free(temp);
}
void print_list(struct Node *head) {
  while (head != NULL) {
    printf("%d ", head->data);
    head = head->next;
  }
  printf("\n");
}
void free_list(struct Node **head) {
  while (*head != NULL) {
    struct Node *next = (*head)->next;
    free(*head);
    *head = next;
  }
}
int main() {
  struct Node *head = NULL;
  add_node(&head, 1);
  add_node(&head, 2);
  add_node(&head, 3);
  print_list(head);
  update_node(head, 3, 30);
  print_list(head);
  delete_node(&head, 2);
  print_list(head);
  if (search_node(head, 1) != NULL) {
    printf("1 is in the list\n");
  }
  free_list(&head);
  return 0;
}
