/*
 * bsp_led.c
 *
 *  Created on: 11 feb 2026
 *      Author: Xavi
 */

#include "bsp_led.h"
#include "stm32f1xx_hal.h"

void bsp_led_on(void)
{
    HAL_GPIO_WritePin(GPIOC, GPIO_PIN_13, GPIO_PIN_RESET);
}

void bsp_led_off(void)
{
    HAL_GPIO_WritePin(GPIOC, GPIO_PIN_13, GPIO_PIN_SET);
}
