/*
 * app.h
 *
 *  Created on: 11 feb 2026
 *      Author: Xavi
 */

#ifndef APP_H_
#define APP_H_

#include "protocol.h"

#define CMD_SENSOR_DATA   0x01
#define CMD_STREAM_ON     0x02
#define CMD_STREAM_OFF    0x03
#define CMD_SET_RATE      0x04
#define CMD_STATUS        0x05

typedef struct __attribute__((packed))
{
    int32_t  bmp_temp_x100;
    uint32_t bmp_pressure_pa;
    int32_t  bmp_altitude_x100;

    int32_t  aht_temp_x100;
    uint16_t aht_hum_x100;

} sensor_packet_t;

void app_init(void);
void app_handle_frame(proto_frame_t *frame);
uint8_t app_stream_enabled(void);
uint32_t app_get_sample_rate(void);

#endif /* APP_H_ */
