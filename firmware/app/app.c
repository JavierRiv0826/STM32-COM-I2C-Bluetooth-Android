/*
 * app.c
 *
 *  Created on: 11 feb 2026
 *      Author: Xavi
 */

#include "app.h"
#include "bsp_led.h"

static uint8_t stream_enabled = 0;
static uint32_t sample_rate_ms = 500;

void app_init(void)
{
    stream_enabled = false;
    sample_rate_ms = 500;

    bsp_led_off();
}

void app_handle_frame(proto_frame_t *frame)
{
    switch (frame->type)
    {
        case CMD_STREAM_ON:
            stream_enabled = 1;
            bsp_led_on();
            break;

        case CMD_STREAM_OFF:
            stream_enabled = 0;
            bsp_led_off();
            break;

        case CMD_SET_RATE:
            if (frame->len == 2)
            {
                sample_rate_ms = (frame->payload[0] << 8) |
                                  frame->payload[1];
            }
            break;

        default:
            break;
    }
}

uint8_t app_stream_enabled(void)
{
    return stream_enabled;
}

uint32_t app_get_sample_rate(void)
{
    return sample_rate_ms;
}

