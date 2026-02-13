/*
 * ring_buffer.h
 *
 *  Created on: 10 feb 2026
 *      Author: Xavi
 */

#ifndef RING_BUFFER_H_
#define RING_BUFFER_H_

#include <stdint.h>
#include <stdbool.h>

#define RB_SIZE 256

typedef struct
{
    uint8_t data[RB_SIZE];
    volatile uint16_t head;
    volatile uint16_t tail;
} ring_buffer_t;

void rb_init(ring_buffer_t *rb);
bool rb_push(ring_buffer_t *rb, uint8_t byte);
bool rb_pop(ring_buffer_t *rb, uint8_t *byte);
bool rb_is_empty(const ring_buffer_t *rb);


#endif /* RING_BUFFER_H_ */
