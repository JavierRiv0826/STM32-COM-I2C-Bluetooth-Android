/*
 * hc05.h
 *
 *  Created on: 10 feb 2026
 *      Author: Xavi
 */

#ifndef HC05_HC05_H_
#define HC05_HC05_H_

#include "stm32f1xx_hal.h"
#include "ring_buffer.h"
#include <stdint.h>
#include <stdbool.h>

#define HC05_DMA_RX_SIZE 64

typedef struct
{
    UART_HandleTypeDef *huart;
    uint8_t dma_rx_buf[HC05_DMA_RX_SIZE];
    ring_buffer_t rx_rb;

} HC05_HandleTypeDef;

void HC05_Init(HC05_HandleTypeDef *hc05, UART_HandleTypeDef *huart);
void HC05_StartRx(HC05_HandleTypeDef *hc05);
void HC05_IRQHandler(HC05_HandleTypeDef *hc05);
bool HC05_ReadByte(HC05_HandleTypeDef *hc05, uint8_t *byte);
void HC05_Send(HC05_HandleTypeDef *hc05, const uint8_t *data, uint16_t len);

#endif /* HC05_HC05_H_ */
