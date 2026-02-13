/*
 * hc05.c
 *
 *  Created on: 10 feb 2026
 *      Author: Xavi
 */

#include "hc05.h"

void HC05_Init(HC05_HandleTypeDef *hc05, UART_HandleTypeDef *huart)
{
	if (!hc05 || !huart)
	        return;

    hc05->huart = huart;
    rb_init(&hc05->rx_rb);
}

void HC05_StartRx(HC05_HandleTypeDef *hc05)
{
    HAL_UART_Receive_DMA(
        hc05->huart,
        hc05->dma_rx_buf,
        HC05_DMA_RX_SIZE
    );

    // Enable IDLE line interrupt
    __HAL_UART_ENABLE_IT(hc05->huart, UART_IT_IDLE);
}

void HC05_IRQHandler(HC05_HandleTypeDef *hc05)
{
    if (__HAL_UART_GET_FLAG(hc05->huart, UART_FLAG_IDLE))
    {
        __HAL_UART_CLEAR_IDLEFLAG(hc05->huart);

        HAL_UART_DMAStop(hc05->huart);

        uint16_t received =
            HC05_DMA_RX_SIZE - __HAL_DMA_GET_COUNTER(hc05->huart->hdmarx);

        for (uint16_t i = 0; i < received; i++)
        {
            rb_push(&hc05->rx_rb, hc05->dma_rx_buf[i]);
        }

        HAL_UART_Receive_DMA(
            hc05->huart,
            hc05->dma_rx_buf,
            HC05_DMA_RX_SIZE
        );
    }
}

bool HC05_ReadByte(HC05_HandleTypeDef *hc05, uint8_t *byte)
{
    return rb_pop(&hc05->rx_rb, byte);
}

void HC05_Send(HC05_HandleTypeDef *hc05, const uint8_t *data, uint16_t len)
{
    HAL_UART_Transmit(hc05->huart, data, len, 100);
}
