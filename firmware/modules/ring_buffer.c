/*
 * ring_buffer.c
 *
 *  Created on: 10 feb 2026
 *      Author: Xavi
 */

#include "ring_buffer.h"

void rb_init(ring_buffer_t *rb)
{
    rb->head = 0;
    rb->tail = 0;
}

bool rb_push(ring_buffer_t *rb, uint8_t byte)
{
    uint16_t next = (rb->head + 1) % RB_SIZE;
    if (next == rb->tail)
        return false; // overflow

    rb->data[rb->head] = byte;
    rb->head = next;
    return true;
}

bool rb_pop(ring_buffer_t *rb, uint8_t *byte)
{
    if (rb->head == rb->tail)
        return false;

    *byte = rb->data[rb->tail];
    rb->tail = (rb->tail + 1) % RB_SIZE;
    return true;
}

bool rb_is_empty(const ring_buffer_t *rb)
{
    return rb->head == rb->tail;
}

